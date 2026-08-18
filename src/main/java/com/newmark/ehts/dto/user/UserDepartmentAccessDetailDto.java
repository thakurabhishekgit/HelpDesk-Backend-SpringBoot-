package com.newmark.ehts.dto.user;

import com.newmark.ehts.dto.common.AuditMetadataDto;
import com.newmark.ehts.dto.common.EnumDetailDto;

import java.util.UUID;

public record UserDepartmentAccessDetailDto(
		UUID departmentId,
		String departmentName,
		EnumDetailDto departmentCode,
		boolean isPrimaryQueue,
		AuditMetadataDto audit) {}
