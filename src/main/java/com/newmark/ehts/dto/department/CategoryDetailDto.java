package com.newmark.ehts.dto.department;

import com.newmark.ehts.dto.common.AuditMetadataDto;

import java.util.List;
import java.util.UUID;

public record CategoryDetailDto(
		UUID id,
		UUID departmentId,
		String name,
		String description,
		boolean isActive,
		List<SubCategoryDetailDto> subCategories,
		AuditMetadataDto audit) {}
