package com.newmark.ehts.dto.sla;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record CreateSlaPolicyRequest(
		@NotBlank String name,
		String description,
		boolean isDefault,
		boolean isActive,
		int warningThresholdPercent,
		@Valid List<SlaPolicyTierItemRequest> tiers) {}
