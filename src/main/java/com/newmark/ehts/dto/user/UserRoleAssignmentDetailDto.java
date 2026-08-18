package com.newmark.ehts.dto.user;

import com.newmark.ehts.dto.common.AuditMetadataDto;
import com.newmark.ehts.dto.common.EnumDetailDto;

import java.time.Instant;

public record UserRoleAssignmentDetailDto(
		EnumDetailDto role,
		Instant effectiveFrom,
		Instant effectiveTo,
		boolean isActive,
		AuditMetadataDto audit) {}
