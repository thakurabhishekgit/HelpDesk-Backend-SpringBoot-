package com.newmark.ehts.dto.incident;

import com.newmark.ehts.domain.enums.IncidentSeverity;
import com.newmark.ehts.domain.enums.TicketVisibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record UpdateIncidentRequest(
		@NotBlank String title,
		@NotBlank String description,
		@NotNull IncidentSeverity severity,
		@NotNull UUID ownerDepartmentId,
		UUID assignedToUserId,
		@NotNull TicketVisibility visibility) {}
