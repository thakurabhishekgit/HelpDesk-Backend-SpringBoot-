package com.newmark.ehts.dto.department;

import com.newmark.ehts.domain.enums.DepartmentCode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record CreateDepartmentRequest(
		@NotBlank String name,
		String description,
		String emailAlias,
		DepartmentCode code,
		int sortOrder,
		boolean isActive,
		@Valid List<CreateDepartmentCategoryRequest> categories) {}
