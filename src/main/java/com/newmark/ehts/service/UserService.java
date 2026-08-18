package com.newmark.ehts.service;

import com.newmark.ehts.domain.entity.Entities;
import com.newmark.ehts.domain.enums.AppEnums;
import com.newmark.ehts.dto.common.DtoModels;
import com.newmark.ehts.repository.*;
import com.newmark.ehts.security.CurrentUser;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class UserService {
	private final UserRepository users; private final UserRoleAssignmentRepository roles;
	private final UserDepartmentAccessRepository access; private final DepartmentRepository departments;
	private final OrganizationRepository organizations; private final CurrentUser current; private final PasswordEncoder encoder;
	public UserService(UserRepository users, UserRoleAssignmentRepository roles, UserDepartmentAccessRepository access,
			DepartmentRepository departments, OrganizationRepository organizations, CurrentUser current, PasswordEncoder encoder) {
		this.users=users; this.roles=roles; this.access=access; this.departments=departments;
		this.organizations=organizations; this.current=current; this.encoder=encoder;
	}
	public Map<String,Object> me(){ return profile(require(current.id())); }
	public byte[] photo(){ return require(current.id()).getProfilePhoto(); }
	public DtoModels.PagedResultDto<Map<String,Object>> list(int skip,int take,Boolean active){
		var all=users.findAll().stream().filter(u->active==null||u.isActive()==active).toList();
		return page(all.stream().map(this::detail).toList(),skip,take);
	}
	public Map<String,Object> get(UUID id){ return detail(require(id)); }
	public List<Map<String,Object>> agents(UUID departmentId){
		Set<UUID> agentIds=roles.findAll().stream().filter(r->r.getRole()!=AppEnums.UserRole.Employee)
				.map(Entities.UserRoleAssignment::getUserId).collect(java.util.stream.Collectors.toSet());
		if(departmentId!=null) agentIds.retainAll(access.findAll().stream().filter(a->a.getDepartmentId().equals(departmentId))
				.map(Entities.UserDepartmentAccess::getUserId).collect(java.util.stream.Collectors.toSet()));
		return users.findAll().stream().filter(u->u.isActive()&&agentIds.contains(u.getId())).map(this::detail).toList();
	}
	@Transactional public Map<String,Object> create(String email,String password,String name,AppEnums.RequesterRoleTier tier,
			List<AppEnums.UserRole> roleValues,List<DepartmentAccessInput> departmentAccess){
		if(users.findAll().stream().anyMatch(u->u.getEmail().equalsIgnoreCase(email))) throw new IllegalStateException("Email already exists.");
		UUID actor=current.id(); UUID orgId=require(actor).getOrganizationId();
		Entities.User u=new Entities.User(); u.setOrganizationId(orgId); u.setEmail(email.toLowerCase());
		u.setPasswordHash(encoder.encode(password)); u.setDisplayName(name); u.setRequesterRoleTier(tier); u.setCreatedBy(actor); users.save(u);
		setRoles(u,roleValues,actor); setAccess(u,departmentAccess,actor); return detail(u);
	}
	@Transactional public Map<String,Object> tier(UUID id,AppEnums.RequesterRoleTier tier){var u=require(id);u.setRequesterRoleTier(tier);u.touch(current.id());return detail(users.save(u));}
	@Transactional public Map<String,Object> roles(UUID id,List<AppEnums.UserRole> values){var u=require(id);setRoles(u,values,current.id());return detail(u);}
	public List<Map<String,Object>> myAccess(){return access(current.id());}
	public List<Map<String,Object>> access(UUID id){require(id);return access.findAll().stream().filter(a->a.getUserId().equals(id)).map(EntityViews::of).toList();}
	@Transactional public List<Map<String,Object>> setAccess(UUID id,List<DepartmentAccessInput> values){
		var u=require(id); var actor=current.id(); setAccess(u,values,actor); return access(id);
	}
	private void setRoles(Entities.User u,List<AppEnums.UserRole> values,UUID actor){
		roles.findAll().stream().filter(r->r.getUserId().equals(u.getId())).forEach(r->{r.softDelete(actor);roles.save(r);});
		for(var value:values==null?List.<AppEnums.UserRole>of():values){var r=new Entities.UserRoleAssignment();r.setOrganizationId(u.getOrganizationId());r.setUserId(u.getId());r.setRole(value);r.setCreatedBy(actor);roles.save(r);}
	}
	private void setAccess(Entities.User u,List<DepartmentAccessInput> values,UUID actor){
		access.findAll().stream().filter(a->a.getUserId().equals(u.getId())).forEach(a->{a.softDelete(actor);access.save(a);});
		for(var v:values==null?List.<DepartmentAccessInput>of():values){departments.findById(v.departmentId()).orElseThrow();
			var a=new Entities.UserDepartmentAccess();a.setOrganizationId(u.getOrganizationId());a.setUserId(u.getId());a.setDepartmentId(v.departmentId());a.setPrimaryQueue(v.isPrimaryQueue());a.setCreatedBy(actor);access.save(a);}
	}
	/** Admin list/detail — includes activeRoles like .NET UserSummary/UserDetail. */
	private Map<String,Object> detail(Entities.User u){
		Map<String,Object> m = EntityViews.of(u);
		m.remove("passwordHash");
		m.remove("profilePhoto");
		var roleInfo = roleInfo(u);
		m.put("roleAssignments", roleInfo.assignments());
		m.put("activeRoles", roleInfo.activeRoleNames());
		m.put("hasProfilePhoto", u.getProfilePhoto() != null && u.getProfilePhoto().length > 0);
		organizations.findById(u.getOrganizationId()).ifPresent(org ->
				m.put("organization", new DtoModels.OrganizationRefDto(org.getId(), org.getCode(), org.getName())));
		return m;
	}

	/** Matches .NET UserProfileDetailDto for GET /api/users/me. */
	private Map<String,Object> profile(Entities.User u){
		Map<String,Object> m = new LinkedHashMap<>();
		m.put("id", u.getId());
		m.put("email", u.getEmail());
		m.put("displayName", u.getDisplayName());
		m.put("employeeId", u.getEmployeeId());
		m.put("jobTitle", u.getJobTitle());
		m.put("department", u.getDepartment());
		m.put("officeLocation", u.getOfficeLocation());
		m.put("phone", u.getPhone());
		m.put("hasProfilePhoto", u.getProfilePhoto() != null && u.getProfilePhoto().length > 0);
		m.put("requesterRoleTier", DtoModels.EnumDetailDto.of(u.getRequesterRoleTier()));
		var roleInfo = roleInfo(u);
		m.put("roleAssignments", roleInfo.assignments());
		m.put("activeRoles", roleInfo.activeRoleNames());
		organizations.findById(u.getOrganizationId()).ifPresentOrElse(
				org -> m.put("organization", Map.of(
						"id", org.getId(),
						"code", org.getCode(),
						"name", org.getName(),
						"isActive", org.isActive())),
				() -> m.put("organization", null));
		m.put("isActive", u.isActive());
		m.put("lastLoginAt", u.getLastLoginAt());
		m.put("audit", DtoModels.AuditMetadataDto.of(u));
		return m;
	}

	private RoleInfo roleInfo(Entities.User u){
		Instant now = Instant.now();
		List<Map<String,Object>> assignments = roles.findAll().stream()
				.filter(r -> r.getUserId().equals(u.getId()))
				.sorted(Comparator.comparing(Entities.UserRoleAssignment::getEffectiveFrom,
						Comparator.nullsLast(Comparator.reverseOrder())))
				.map(r -> {
					boolean isActive = (r.getEffectiveFrom() == null || !r.getEffectiveFrom().isAfter(now))
							&& (r.getEffectiveTo() == null || r.getEffectiveTo().isAfter(now));
					Map<String,Object> row = new LinkedHashMap<>();
					row.put("role", DtoModels.EnumDetailDto.of(r.getRole()));
					row.put("effectiveFrom", r.getEffectiveFrom());
					row.put("effectiveTo", r.getEffectiveTo());
					row.put("isActive", isActive);
					row.put("audit", DtoModels.AuditMetadataDto.of(r));
					return row;
				})
				.toList();
		List<String> activeRoleNames = assignments.stream()
				.filter(a -> Boolean.TRUE.equals(a.get("isActive")))
				.map(a -> ((DtoModels.EnumDetailDto) a.get("role")).name())
				.toList();
		return new RoleInfo(assignments, activeRoleNames);
	}

	private record RoleInfo(List<Map<String,Object>> assignments, List<String> activeRoleNames) {}

	private Entities.User require(UUID id){return users.findById(id).orElseThrow(()->new NoSuchElementException("User not found."));}
	private <T> DtoModels.PagedResultDto<T> page(List<T> all,int skip,int take){int from=Math.min(Math.max(skip,0),all.size()),to=Math.min(from+Math.clamp(take,1,100),all.size());return DtoModels.PagedResultDto.of(all.subList(from,to),all.size(),skip,take);}
	public record DepartmentAccessInput(UUID departmentId,boolean isPrimaryQueue){}
}
