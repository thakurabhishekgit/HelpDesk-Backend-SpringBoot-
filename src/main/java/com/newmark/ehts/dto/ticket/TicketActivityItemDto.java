package com.newmark.ehts.dto.ticket;

import com.newmark.ehts.dto.common.EnumDetailDto;

import java.time.Instant;
import java.util.UUID;

public record TicketActivityItemDto(
		UUID id,
		String kind,
		String title,
		String details,
		UserReferenceDto actor,
		Instant occurredAt,
		String relatedField,
		EnumDetailDto slaEventType,
		EnumDetailDto metricType) {}
