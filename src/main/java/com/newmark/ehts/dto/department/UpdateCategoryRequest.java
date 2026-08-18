package com.newmark.ehts.dto.department;

import jakarta.validation.constraints.NotBlank;

public record UpdateCategoryRequest(@NotBlank String name, String description, boolean isActive) {}
