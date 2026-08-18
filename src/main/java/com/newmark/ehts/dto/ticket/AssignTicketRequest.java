package com.newmark.ehts.dto.ticket;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AssignTicketRequest(@NotNull UUID assignedToUserId, String reason) {}
