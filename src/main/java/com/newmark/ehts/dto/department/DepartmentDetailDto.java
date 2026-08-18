package com.newmark.ehts.dto.department;

import com.newmark.ehts.dto.common.AuditMetadataDto;
import com.newmark.ehts.dto.common.EnumDetailDto;

import java.util.List;
import java.util.UUID;

public record DepartmentDetailDto(
		UUID id,
		EnumDetailDto code,
		String name,
		String description,
		String emailAlias,
		boolean isActive,
		int sortOrder,
		List<CategoryDetailDto> categories,
		AuditMetadataDto audit) {}
