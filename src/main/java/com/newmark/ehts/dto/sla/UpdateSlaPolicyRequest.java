package com.newmark.ehts.dto.sla;

import jakarta.validation.constraints.NotBlank;

public record UpdateSlaPolicyRequest(
		@NotBlank String name, String description, boolean isDefault, boolean isActive, int warningThresholdPercent) {}
