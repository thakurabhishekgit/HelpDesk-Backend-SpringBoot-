package com.newmark.ehts.dto.department;

import com.newmark.ehts.dto.common.AuditMetadataDto;

import java.util.UUID;

public record CategorySummaryDetailDto(
		UUID id,
		UUID departmentId,
		String name,
		String description,
		boolean isActive,
		int subCategoryCount,
		AuditMetadataDto audit) {}
