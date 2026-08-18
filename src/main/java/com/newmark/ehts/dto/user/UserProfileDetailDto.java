package com.newmark.ehts.dto.user;

import com.newmark.ehts.dto.common.AuditMetadataDto;
import com.newmark.ehts.dto.common.EnumDetailDto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record UserProfileDetailDto(
		UUID id,
		String email,
		String displayName,
		String employeeId,
		String jobTitle,
		String department,
		String officeLocation,
		String phone,
		boolean hasProfilePhoto,
		EnumDetailDto requesterRoleTier,
		List<UserRoleAssignmentDetailDto> roleAssignments,
		List<String> activeRoles,
		OrganizationReferenceDetailDto organization,
		boolean isActive,
		Instant lastLoginAt,
		AuditMetadataDto audit) {}
