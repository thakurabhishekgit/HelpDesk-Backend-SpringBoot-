package com.newmark.ehts.dto.department;

import jakarta.validation.constraints.NotBlank;

public record UpdateDepartmentRequest(
		@NotBlank String name, String description, String emailAlias, int sortOrder, boolean isActive) {}
