package com.newmark.ehts.dto.ticket;

import java.time.Instant;
import java.util.UUID;

public record TicketHistoryDetailDto(
		UUID id, String fieldName, String oldValue, String newValue, UserReferenceDto changedBy, Instant createdAt) {}
