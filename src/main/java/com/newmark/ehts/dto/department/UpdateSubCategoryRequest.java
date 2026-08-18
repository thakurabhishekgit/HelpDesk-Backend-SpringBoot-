package com.newmark.ehts.dto.department;

import jakarta.validation.constraints.NotBlank;

public record UpdateSubCategoryRequest(@NotBlank String name, boolean isActive) {}
