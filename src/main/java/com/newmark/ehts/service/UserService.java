package com.newmark.ehts.service;

import com.newmark.ehts.domain.entity.Entities;
import com.newmark.ehts.domain.enums.AppEnums;
import com.newmark.ehts.dto.common.DtoModels;
import com.newmark.ehts.repository.DepartmentRepository;
import com.newmark.ehts.repository.OrganizationRepository;
import com.newmark.ehts.repository.UserDepartmentAccessRepository;
import com.newmark.ehts.repository.UserRepository;
import com.newmark.ehts.repository.UserRoleAssignmentRepository;
import com.newmark.ehts.security.CurrentUser;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {
	private final UserRepository users;
	private final UserRoleAssignmentRepository roles;
	private final UserDepartmentAccessRepository access;
	private final DepartmentRepository departments;
	private final OrganizationRepository organizations;
	private final CurrentUser current;
	private final PasswordEncoder encoder;

	public UserService(
			UserRepository users,
			UserRoleAssignmentRepository roles,
			UserDepartmentAccessRepository access,
			DepartmentRepository departments,
			OrganizationRepository organizations,
			CurrentUser current,
			PasswordEncoder encoder) {
		this.users = users;
		this.roles = roles;
		this.access = access;
		this.departments = departments;
		this.organizations = organizations;
		this.current = current;
		this.encoder = encoder;
	}

	public Map<String, Object> me() {
		return profile(require(current.id()));
	}

	public byte[] photo() {
		return require(current.id()).getProfilePhoto();
	}

	public DtoModels.PagedResultDto<Map<String, Object>> list(int skip, int take, Boolean active) {
		var all = users.findAll().stream()
				.filter(user -> active == null || user.isActive() == active)
				.toList();
		return DtoModels.PagedResultDto.slice(all.stream().map(this::detail).toList(), skip, take);
	}

	public Map<String, Object> get(UUID id) {
		return detail(require(id));
	}

	public List<Map<String, Object>> agents(UUID departmentId) {
		Set<UUID> agentIds = roles.findAll().stream()
				.filter(role -> role.getRole() != AppEnums.UserRole.Employee)
				.map(Entities.UserRoleAssignment::getUserId)
				.collect(Collectors.toSet());
		if (departmentId != null) {
			agentIds.retainAll(access.findAll().stream()
					.filter(item -> item.getDepartmentId().equals(departmentId))
					.map(Entities.UserDepartmentAccess::getUserId)
					.collect(Collectors.toSet()));
		}
		return users.findAll().stream()
				.filter(user -> user.isActive() && agentIds.contains(user.getId()))
				.map(this::detail)
				.toList();
	}

	@Transactional
	public Map<String, Object> create(
			String email,
			String password,
			String name,
			AppEnums.RequesterRoleTier tier,
			List<AppEnums.UserRole> roleValues,
			List<DepartmentAccessInput> departmentAccess) {
		boolean exists = users.findAll().stream().anyMatch(user -> user.getEmail().equalsIgnoreCase(email));
		if (exists) {
			throw new IllegalStateException("Email already exists.");
		}
		UUID actor = current.id();
		UUID orgId = require(actor).getOrganizationId();
		Entities.User user = new Entities.User();
		user.setOrganizationId(orgId);
		user.setEmail(email.toLowerCase());
		user.setPasswordHash(encoder.encode(password));
		user.setDisplayName(name);
		user.setRequesterRoleTier(tier);
		user.setCreatedBy(actor);
		users.save(user);
		setRoles(user, roleValues, actor);
		setAccess(user, departmentAccess, actor);
		return detail(user);
	}

	@Transactional
	public Map<String, Object> tier(UUID id, AppEnums.RequesterRoleTier tier) {
		var user = require(id);
		user.setRequesterRoleTier(tier);
		user.touch(current.id());
		return detail(users.save(user));
	}

	@Transactional
	public Map<String, Object> roles(UUID id, List<AppEnums.UserRole> values) {
		var user = require(id);
		setRoles(user, values, current.id());
		return detail(user);
	}

	public List<Map<String, Object>> myAccess() {
		return access(current.id());
	}

	public List<Map<String, Object>> access(UUID id) {
		require(id);
		return access.findAll().stream()
				.filter(item -> item.getUserId().equals(id))
				.map(EntityViews::of)
				.toList();
	}

	@Transactional
	public List<Map<String, Object>> setAccess(UUID id, List<DepartmentAccessInput> values) {
		var user = require(id);
		var actor = current.id();
		setAccess(user, values, actor);
		return access(id);
	}

	private void setRoles(Entities.User user, List<AppEnums.UserRole> values, UUID actor) {
		roles.findAll().stream()
				.filter(role -> role.getUserId().equals(user.getId()))
				.forEach(role -> {
					role.softDelete(actor);
					roles.save(role);
				});
		for (var value : values == null ? List.<AppEnums.UserRole>of() : values) {
			var role = new Entities.UserRoleAssignment();
			role.setOrganizationId(user.getOrganizationId());
			role.setUserId(user.getId());
			role.setRole(value);
			role.setCreatedBy(actor);
			roles.save(role);
		}
	}

	private void setAccess(Entities.User user, List<DepartmentAccessInput> values, UUID actor) {
		access.findAll().stream()
				.filter(item -> item.getUserId().equals(user.getId()))
				.forEach(item -> {
					item.softDelete(actor);
					access.save(item);
				});
		for (var value : values == null ? List.<DepartmentAccessInput>of() : values) {
			departments.findById(value.departmentId()).orElseThrow();
			var item = new Entities.UserDepartmentAccess();
			item.setOrganizationId(user.getOrganizationId());
			item.setUserId(user.getId());
			item.setDepartmentId(value.departmentId());
			item.setPrimaryQueue(value.isPrimaryQueue());
			item.setCreatedBy(actor);
			access.save(item);
		}
	}

	/** Admin list/detail — includes activeRoles like .NET UserSummary/UserDetail. */
	private Map<String, Object> detail(Entities.User user) {
		Map<String, Object> view = EntityViews.of(user);
		view.remove("passwordHash");
		view.remove("profilePhoto");
		var roleInfo = roleInfo(user);
		view.put("roleAssignments", roleInfo.assignments());
		view.put("activeRoles", roleInfo.activeRoleNames());
		view.put("hasProfilePhoto", user.getProfilePhoto() != null && user.getProfilePhoto().length > 0);
		organizations.findById(user.getOrganizationId()).ifPresent(org ->
				view.put("organization", new DtoModels.OrganizationRefDto(org.getId(), org.getCode(), org.getName())));
		return view;
	}

	/** Matches .NET UserProfileDetailDto for GET /api/users/me. */
	private Map<String, Object> profile(Entities.User user) {
		Map<String, Object> view = new LinkedHashMap<>();
		view.put("id", user.getId());
		view.put("email", user.getEmail());
		view.put("displayName", user.getDisplayName());
		view.put("employeeId", user.getEmployeeId());
		view.put("jobTitle", user.getJobTitle());
		view.put("department", user.getDepartment());
		view.put("officeLocation", user.getOfficeLocation());
		view.put("phone", user.getPhone());
		view.put("hasProfilePhoto", user.getProfilePhoto() != null && user.getProfilePhoto().length > 0);
		view.put("requesterRoleTier", DtoModels.EnumDetailDto.of(user.getRequesterRoleTier()));
		var roleInfo = roleInfo(user);
		view.put("roleAssignments", roleInfo.assignments());
		view.put("activeRoles", roleInfo.activeRoleNames());
		organizations.findById(user.getOrganizationId()).ifPresentOrElse(
				org -> view.put(
						"organization",
						Map.of(
								"id", org.getId(),
								"code", org.getCode(),
								"name", org.getName(),
								"isActive", org.isActive())),
				() -> view.put("organization", null));
		view.put("isActive", user.isActive());
		view.put("lastLoginAt", user.getLastLoginAt());
		view.put("audit", DtoModels.AuditMetadataDto.of(user));
		return view;
	}

	private RoleInfo roleInfo(Entities.User user) {
		Instant now = Instant.now();
		List<Map<String, Object>> assignments = roles.findAll().stream()
				.filter(role -> role.getUserId().equals(user.getId()))
				.sorted(Comparator.comparing(
						Entities.UserRoleAssignment::getEffectiveFrom,
						Comparator.nullsLast(Comparator.reverseOrder())))
				.map(role -> {
					boolean isActive = (role.getEffectiveFrom() == null || !role.getEffectiveFrom().isAfter(now))
							&& (role.getEffectiveTo() == null || role.getEffectiveTo().isAfter(now));
					Map<String, Object> row = new LinkedHashMap<>();
					row.put("role", DtoModels.EnumDetailDto.of(role.getRole()));
					row.put("effectiveFrom", role.getEffectiveFrom());
					row.put("effectiveTo", role.getEffectiveTo());
					row.put("isActive", isActive);
					row.put("audit", DtoModels.AuditMetadataDto.of(role));
					return row;
				})
				.toList();
		List<String> activeRoleNames = assignments.stream()
				.filter(assignment -> Boolean.TRUE.equals(assignment.get("isActive")))
				.map(assignment -> ((DtoModels.EnumDetailDto) assignment.get("role")).name())
				.toList();
		return new RoleInfo(assignments, activeRoleNames);
	}

	private record RoleInfo(List<Map<String, Object>> assignments, List<String> activeRoleNames) {}

	private Entities.User require(UUID id) {
		return users.findById(id).orElseThrow(() -> new NoSuchElementException("User not found."));
	}

	public record DepartmentAccessInput(UUID departmentId, boolean isPrimaryQueue) {}
}
