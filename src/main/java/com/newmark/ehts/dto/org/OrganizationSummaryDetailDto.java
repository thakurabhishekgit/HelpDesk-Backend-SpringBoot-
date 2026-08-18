package com.newmark.ehts.dto.org;

import com.newmark.ehts.dto.common.AuditMetadataDto;

import java.util.UUID;

public record OrganizationSummaryDetailDto(
		UUID id,
		String code,
		String name,
		boolean isActive,
		int userCount,
		int departmentCount,
		AuditMetadataDto audit) {}
