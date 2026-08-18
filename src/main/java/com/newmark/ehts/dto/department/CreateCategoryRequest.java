package com.newmark.ehts.dto.department;

import jakarta.validation.constraints.NotBlank;

public record CreateCategoryRequest(@NotBlank String name, String description, boolean isActive) {}
