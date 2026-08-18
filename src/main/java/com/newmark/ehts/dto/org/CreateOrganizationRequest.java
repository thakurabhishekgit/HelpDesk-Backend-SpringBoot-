package com.newmark.ehts.dto.org;

import jakarta.validation.constraints.NotBlank;

public record CreateOrganizationRequest(@NotBlank String code, @NotBlank String name, boolean isActive) {}
