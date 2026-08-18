package com.newmark.ehts.dto.incident;

import com.newmark.ehts.domain.enums.IncidentStatus;
import jakarta.validation.constraints.NotBlank;

public record CreateIncidentUpdateRequest(@NotBlank String message, boolean isPublic, IncidentStatus statusChange) {}
