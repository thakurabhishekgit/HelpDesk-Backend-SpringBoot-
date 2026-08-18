package com.newmark.ehts.dto.ai;

import jakarta.validation.constraints.NotBlank;

public record TicketClassificationRequest(@NotBlank String subject, @NotBlank String description) {}
