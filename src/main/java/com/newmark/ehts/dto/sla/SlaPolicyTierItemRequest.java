package com.newmark.ehts.dto.sla;

import com.newmark.ehts.domain.enums.RequesterRoleTier;
import com.newmark.ehts.domain.enums.TicketPriority;
import jakarta.validation.constraints.NotNull;

public record SlaPolicyTierItemRequest(
		@NotNull RequesterRoleTier requesterRoleTier,
		@NotNull TicketPriority priority,
		int firstResponseMinutes,
		int resolutionMinutes) {}
