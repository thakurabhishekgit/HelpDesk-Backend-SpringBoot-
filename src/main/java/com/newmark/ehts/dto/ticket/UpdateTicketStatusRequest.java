package com.newmark.ehts.dto.ticket;

import com.newmark.ehts.domain.enums.TicketStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateTicketStatusRequest(@NotNull TicketStatus status, String resolutionNotes) {}
