package com.newmark.ehts.mapper;

import com.newmark.ehts.domain.entity.Department;
import com.newmark.ehts.domain.entity.Organization;
import com.newmark.ehts.domain.entity.User;
import com.newmark.ehts.domain.entity.UserDepartmentAccess;
import com.newmark.ehts.domain.entity.UserRoleAssignment;
import com.newmark.ehts.dto.common.AuditMetadataDto;
import com.newmark.ehts.dto.common.EnumDetailDto;
import com.newmark.ehts.dto.user.AgentUserDetailDto;
import com.newmark.ehts.dto.user.DepartmentAgentCandidateDetailDto;
import com.newmark.ehts.dto.user.UserDepartmentAccessDetailDto;
import com.newmark.ehts.dto.user.UserDetailDto;
import com.newmark.ehts.dto.user.UserProfileDetailDto;
import com.newmark.ehts.dto.user.UserRoleAssignmentDetailDto;
import com.newmark.ehts.dto.user.UserSummaryDetailDto;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserMapper {
	private final ReferenceMapper refs;

	public UserMapper(ReferenceMapper refs) {
		this.refs = refs;
	}

	public UserProfileDetailDto toProfile(User user, List<UserRoleAssignment> assignments, Organization organization) {
		var roles = roleDetails(assignments);
		return new UserProfileDetailDto(
				user.getId(),
				user.getEmail(),
				user.getDisplayName(),
				user.getEmployeeId(),
				user.getJobTitle(),
				user.getDepartment(),
				user.getOfficeLocation(),
				user.getPhone(),
				user.hasProfilePhoto(),
				EnumDetailDto.of(user.getRequesterRoleTier()),
				roles,
				activeRoleNames(roles),
				refs.organization(organization),
				user.isActive(),
				user.getLastLoginAt(),
				AuditMetadataDto.from(user));
	}

	public UserDetailDto toDetail(User user, List<UserRoleAssignment> assignments, Organization organization) {
		var roles = roleDetails(assignments);
		return new UserDetailDto(
				user.getId(),
				user.getEmail(),
				user.getDisplayName(),
				user.getEmployeeId(),
				user.getJobTitle(),
				user.getDepartment(),
				user.getOfficeLocation(),
				user.getPhone(),
				user.hasProfilePhoto(),
				EnumDetailDto.of(user.getRequesterRoleTier()),
				roles,
				activeRoleNames(roles),
				refs.organization(organization),
				user.isActive(),
				user.getLastLoginAt(),
				AuditMetadataDto.from(user));
	}

	public UserSummaryDetailDto toSummary(User user, List<UserRoleAssignment> assignments) {
		var roles = roleDetails(assignments);
		return new UserSummaryDetailDto(
				user.getId(),
				user.getEmail(),
				user.getDisplayName(),
				EnumDetailDto.of(user.getRequesterRoleTier()),
				activeRoleNames(roles),
				user.isActive(),
				user.getLastLoginAt(),
				user.getCreatedAt());
	}

	public UserDepartmentAccessDetailDto toAccess(UserDepartmentAccess access, Department department) {
		return new UserDepartmentAccessDetailDto(
				access.getDepartmentId(),
				department == null ? "Unknown" : department.getName(),
				department == null ? null : EnumDetailDto.of(department.getCode()),
				access.isPrimaryQueue(),
				AuditMetadataDto.from(access));
	}

	public AgentUserDetailDto toAgent(User user, boolean primaryQueue) {
		return new AgentUserDetailDto(
				user.getId(), user.getEmail(), user.getDisplayName(), primaryQueue, user.hasProfilePhoto());
	}

	public DepartmentAgentCandidateDetailDto toCandidate(
			User user, List<UserRoleAssignment> assignments, boolean hasAccess) {
		return new DepartmentAgentCandidateDetailDto(
				user.getId(),
				user.getEmail(),
				user.getDisplayName(),
				activeRoleNames(roleDetails(assignments)),
				hasAccess,
				user.hasProfilePhoto());
	}

	public List<UserRoleAssignmentDetailDto> roleDetails(List<UserRoleAssignment> assignments) {
		return assignments.stream()
				.sorted((a, b) -> {
					if (a.getEffectiveFrom() == null && b.getEffectiveFrom() == null) {
						return 0;
					}
					if (a.getEffectiveFrom() == null) {
						return 1;
					}
					if (b.getEffectiveFrom() == null) {
						return -1;
					}
					return b.getEffectiveFrom().compareTo(a.getEffectiveFrom());
				})
				.map(role -> new UserRoleAssignmentDetailDto(
						EnumDetailDto.of(role.getRole()),
						role.getEffectiveFrom(),
						role.getEffectiveTo(),
						role.isCurrentlyActive(),
						AuditMetadataDto.from(role)))
				.toList();
	}

	public List<String> activeRoleNames(List<UserRoleAssignmentDetailDto> roles) {
		return roles.stream().filter(UserRoleAssignmentDetailDto::isActive).map(r -> r.role().name()).toList();
	}

	public List<String> activeRoleNamesFrom(List<UserRoleAssignment> assignments) {
		return activeRoleNames(roleDetails(assignments));
	}
}
