package com.newmark.ehts.dto.incident;

import com.newmark.ehts.domain.enums.IncidentStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateIncidentStatusRequest(@NotNull IncidentStatus status) {}
