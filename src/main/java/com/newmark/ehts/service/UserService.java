package com.newmark.ehts.service;

import com.newmark.ehts.domain.entity.Organization;
import com.newmark.ehts.domain.entity.User;
import com.newmark.ehts.domain.entity.UserDepartmentAccess;
import com.newmark.ehts.domain.entity.UserRoleAssignment;
import com.newmark.ehts.domain.enums.RequesterRoleTier;
import com.newmark.ehts.domain.enums.TicketStatus;
import com.newmark.ehts.domain.enums.UserRole;
import com.newmark.ehts.dto.common.PagedResultDto;
import com.newmark.ehts.dto.user.AssignRolesRequest;
import com.newmark.ehts.dto.user.CreateUserRequest;
import com.newmark.ehts.dto.user.DepartmentAccessItemRequest;
import com.newmark.ehts.dto.user.AgentUserDetailDto;
import com.newmark.ehts.dto.user.MyTicketSummaryDetailDto;
import com.newmark.ehts.dto.user.SetUserDepartmentAccessRequest;
import com.newmark.ehts.dto.user.UpdateRequesterRoleTierRequest;
import com.newmark.ehts.dto.user.UserDepartmentAccessDetailDto;
import com.newmark.ehts.dto.user.UserDetailDto;
import com.newmark.ehts.dto.user.UserProfileDetailDto;
import com.newmark.ehts.dto.user.UserSummaryDetailDto;
import com.newmark.ehts.mapper.UserMapper;
import com.newmark.ehts.repository.DepartmentRepository;
import com.newmark.ehts.repository.OrganizationRepository;
import com.newmark.ehts.repository.TicketRepository;
import com.newmark.ehts.repository.UserDepartmentAccessRepository;
import com.newmark.ehts.repository.UserRepository;
import com.newmark.ehts.repository.UserRoleAssignmentRepository;
import com.newmark.ehts.security.CurrentUser;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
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
	private final TicketRepository tickets;
	private final CurrentUser current;
	private final PasswordEncoder encoder;
	private final UserMapper mapper;

	public UserService(
			UserRepository users,
			UserRoleAssignmentRepository roles,
			UserDepartmentAccessRepository access,
			DepartmentRepository departments,
			OrganizationRepository organizations,
			TicketRepository tickets,
			CurrentUser current,
			PasswordEncoder encoder,
			UserMapper mapper) {
		this.users = users;
		this.roles = roles;
		this.access = access;
		this.departments = departments;
		this.organizations = organizations;
		this.tickets = tickets;
		this.current = current;
		this.encoder = encoder;
		this.mapper = mapper;
	}

	public UserProfileDetailDto me() {
		return mapper.toProfile(require(current.id()), roles.findByUserId(current.id()), org(require(current.id())));
	}

	public UserProfileDetailDto directory(UUID id) {
		User user = require(id);
		return mapper.toProfile(user, roles.findByUserId(id), org(user));
	}

	public ResponseEntity<byte[]> myPhoto() {
		return photo(current.id());
	}

	public ResponseEntity<byte[]> photo(UUID id) {
		User user = require(id);
		if (!user.hasProfilePhoto()) {
			return ResponseEntity.notFound().build();
		}
		MediaType type = user.getProfilePhotoContentType() == null
				? MediaType.IMAGE_JPEG
				: MediaType.parseMediaType(user.getProfilePhotoContentType());
		return ResponseEntity.ok().contentType(type).body(user.getProfilePhoto());
	}

	public PagedResultDto<UserSummaryDetailDto> list(
			int skip,
			int take,
			Boolean active,
			String search,
			RequesterRoleTier tier,
			String joinedWithin,
			Instant joinedFrom,
			Instant joinedTo,
			String sortBy) {
		Instant from = joinedFrom;
		Instant to = joinedTo;
		if (joinedWithin != null) {
			Instant now = Instant.now();
			from = switch (joinedWithin.toLowerCase(Locale.ROOT)) {
				case "today" -> now.truncatedTo(ChronoUnit.DAYS);
				case "7d" -> now.minus(7, ChronoUnit.DAYS);
				case "30d" -> now.minus(30, ChronoUnit.DAYS);
				default -> from;
			};
		}
		String q = search == null ? "" : search.toLowerCase(Locale.ROOT);
		Instant filterFrom = from;
		Instant filterTo = to;
		Comparator<User> comparator = switch (sortBy == null ? "name" : sortBy) {
			case "tierAsc" -> Comparator.comparing(u -> u.getRequesterRoleTier().getValue());
			case "tierDesc" -> Comparator.<User, Integer>comparing(u -> u.getRequesterRoleTier().getValue()).reversed();
			case "joinedAsc" -> Comparator.comparing(User::getCreatedAt);
			case "joinedDesc" -> Comparator.comparing(User::getCreatedAt).reversed();
			default -> Comparator.comparing(User::getDisplayName, String.CASE_INSENSITIVE_ORDER);
		};
		var items = users.findAll().stream()
				.filter(user -> active == null || user.isActive() == active)
				.filter(user -> tier == null || user.getRequesterRoleTier() == tier)
				.filter(user -> q.isBlank()
						|| user.getEmail().toLowerCase(Locale.ROOT).contains(q)
						|| user.getDisplayName().toLowerCase(Locale.ROOT).contains(q))
				.filter(user -> filterFrom == null || !user.getCreatedAt().isBefore(filterFrom))
				.filter(user -> filterTo == null || !user.getCreatedAt().isAfter(filterTo))
				.sorted(comparator)
				.map(user -> mapper.toSummary(user, roles.findByUserId(user.getId())))
				.toList();
		return PagedResultDto.slice(items, skip, take);
	}

	public UserDetailDto get(UUID id) {
		User user = require(id);
		return mapper.toDetail(user, roles.findByUserId(id), org(user));
	}

	public List<AgentUserDetailDto> agents(UUID departmentId) {
		Set<UUID> agentIds = roles.findAll().stream()
				.filter(role -> role.getRole() != UserRole.Employee && role.isCurrentlyActive())
				.map(UserRoleAssignment::getUserId)
				.collect(Collectors.toSet());
		Set<UUID> primary = Set.of();
		if (departmentId != null) {
			var deptAccess = access.findByDepartmentId(departmentId);
			agentIds.retainAll(deptAccess.stream().map(UserDepartmentAccess::getUserId).collect(Collectors.toSet()));
			primary = deptAccess.stream()
					.filter(UserDepartmentAccess::isPrimaryQueue)
					.map(UserDepartmentAccess::getUserId)
					.collect(Collectors.toSet());
		}
		Set<UUID> primaryIds = primary;
		return users.findAll().stream()
				.filter(user -> user.isActive() && agentIds.contains(user.getId()))
				.map(user -> mapper.toAgent(user, primaryIds.contains(user.getId())))
				.toList();
	}

	@Transactional
	public UserDetailDto create(CreateUserRequest request) {
		if (users.findByEmailIgnoreCase(request.email()).isPresent()) {
			throw new IllegalStateException("Email already exists.");
		}
		UUID actor = current.id();
		UUID orgId = require(actor).getOrganizationId();
		User user = new User();
		user.setOrganizationId(orgId);
		user.setEmail(request.email().toLowerCase(Locale.ROOT));
		user.setPasswordHash(encoder.encode(request.password()));
		user.setDisplayName(request.displayName());
		user.setRequesterRoleTier(request.requesterRoleTier());
		user.setCreatedBy(actor);
		users.save(user);
		setRoles(user, request.roles(), null, actor);
		if (request.departmentAccess() != null) {
			setAccess(user, request.departmentAccess(), actor);
		}
		return get(user.getId());
	}

	@Transactional
	public UserDetailDto tier(UUID id, UpdateRequesterRoleTierRequest request) {
		var user = require(id);
		user.setRequesterRoleTier(request.requesterRoleTier());
		user.touch(current.id());
		users.save(user);
		return get(id);
	}

	@Transactional
	public UserDetailDto roles(UUID id, AssignRolesRequest request) {
		var user = require(id);
		setRoles(user, request.roles(), request.effectiveFrom(), current.id());
		return get(id);
	}

	public List<UserDepartmentAccessDetailDto> myAccess() {
		return access(current.id());
	}

	public List<UserDepartmentAccessDetailDto> access(UUID id) {
		require(id);
		return access.findByUserId(id).stream()
				.map(item -> mapper.toAccess(item, departments.findById(item.getDepartmentId()).orElse(null)))
				.toList();
	}

	@Transactional
	public List<UserDepartmentAccessDetailDto> setAccess(UUID id, SetUserDepartmentAccessRequest request) {
		var user = require(id);
		setAccess(user, request.departments(), current.id());
		return access(id);
	}

	public MyTicketSummaryDetailDto myTicketSummary() {
		UUID me = current.id();
		var mine = tickets.findByRequesterId(me);
		int total = mine.size();
		int open = (int) mine.stream().filter(t -> t.getStatus().isActive()).count();
		int resolved = (int) mine.stream().filter(t -> t.getStatus() == TicketStatus.Resolved).count();
		int closed = (int) mine.stream()
				.filter(t -> t.getStatus() == TicketStatus.Closed || t.getStatus() == TicketStatus.Cancelled)
				.count();
		return new MyTicketSummaryDetailDto(total, open, resolved, closed);
	}

	private void setRoles(User user, List<UserRole> values, Instant effectiveFrom, UUID actor) {
		roles.findByUserId(user.getId()).forEach(role -> {
			role.softDelete(actor);
			roles.save(role);
		});
		for (var value : values == null ? List.<UserRole>of() : values) {
			var role = new UserRoleAssignment();
			role.setOrganizationId(user.getOrganizationId());
			role.setUserId(user.getId());
			role.setRole(value);
			role.setEffectiveFrom(effectiveFrom);
			role.setCreatedBy(actor);
			roles.save(role);
		}
	}

	private void setAccess(User user, List<DepartmentAccessItemRequest> values, UUID actor) {
		access.findByUserId(user.getId()).forEach(item -> {
			item.softDelete(actor);
			access.save(item);
		});
		for (var value : values == null ? List.<DepartmentAccessItemRequest>of() : values) {
			departments.findById(value.departmentId()).orElseThrow();
			var item = new UserDepartmentAccess();
			item.setOrganizationId(user.getOrganizationId());
			item.setUserId(user.getId());
			item.setDepartmentId(value.departmentId());
			item.setPrimaryQueue(value.isPrimaryQueue());
			item.setCreatedBy(actor);
			access.save(item);
		}
	}

	private Organization org(User user) {
		return organizations.findById(user.getOrganizationId()).orElse(null);
	}

	private User require(UUID id) {
		return users.findById(id).orElseThrow(() -> new NoSuchElementException("User not found."));
	}
}
