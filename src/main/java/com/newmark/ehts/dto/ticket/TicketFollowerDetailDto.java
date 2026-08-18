package com.newmark.ehts.dto.ticket;

import java.time.Instant;
import java.util.UUID;

public record TicketFollowerDetailDto(UUID id, UserReferenceDto user, Instant createdAt) {}
