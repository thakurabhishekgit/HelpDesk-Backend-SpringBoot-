package com.newmark.ehts.dto.org;

import jakarta.validation.constraints.NotBlank;

public record UpdateOrganizationRequest(@NotBlank String name, boolean isActive) {}
