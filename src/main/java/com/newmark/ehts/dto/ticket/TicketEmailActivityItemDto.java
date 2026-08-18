package com.newmark.ehts.dto.ticket;

import com.newmark.ehts.dto.common.EnumDetailDto;

import java.time.Instant;
import java.util.UUID;

public record TicketEmailActivityItemDto(
		UUID id,
		EnumDetailDto kind,
		String subject,
		String recipientEmail,
		String recipientDisplayName,
		String summary,
		boolean succeeded,
		String errorMessage,
		String outlookWebLink,
		UserReferenceDto triggeredBy,
		Instant sentAt) {}
