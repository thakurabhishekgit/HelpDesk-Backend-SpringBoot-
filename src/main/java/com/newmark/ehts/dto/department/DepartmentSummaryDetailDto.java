package com.newmark.ehts.dto.department;

import com.newmark.ehts.dto.common.AuditMetadataDto;
import com.newmark.ehts.dto.common.EnumDetailDto;

import java.util.UUID;

public record DepartmentSummaryDetailDto(
		UUID id,
		EnumDetailDto code,
		String name,
		String emailAlias,
		boolean isActive,
		int sortOrder,
		int categoryCount,
		AuditMetadataDto audit) {}
