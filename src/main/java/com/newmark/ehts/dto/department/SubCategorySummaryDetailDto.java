package com.newmark.ehts.dto.department;

import com.newmark.ehts.dto.common.AuditMetadataDto;

import java.util.UUID;

public record SubCategorySummaryDetailDto(
		UUID id,
		UUID categoryId,
		String categoryName,
		UUID departmentId,
		String name,
		boolean isActive,
		Integer firstResponseMinutes,
		Integer resolutionMinutes,
		AuditMetadataDto audit) {}
