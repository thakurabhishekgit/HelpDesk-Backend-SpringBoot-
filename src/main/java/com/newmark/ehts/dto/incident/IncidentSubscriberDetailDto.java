package com.newmark.ehts.dto.incident;

import com.newmark.ehts.dto.ticket.UserReferenceDto;

import java.time.Instant;
import java.util.UUID;

public record IncidentSubscriberDetailDto(
		UUID id, UserReferenceDto user, boolean isAffected, Instant subscribedAt, UUID sourceTicketId) {}
