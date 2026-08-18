package com.newmark.ehts.dto.department;

import jakarta.validation.constraints.NotBlank;

public record CreateSubCategoryRequest(@NotBlank String name, boolean isActive) {}
