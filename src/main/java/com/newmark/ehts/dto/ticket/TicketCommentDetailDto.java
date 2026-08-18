package com.newmark.ehts.dto.ticket;

import com.newmark.ehts.dto.common.AuditMetadataDto;
import com.newmark.ehts.dto.common.EnumDetailDto;

import java.time.Instant;
import java.util.UUID;

public record TicketCommentDetailDto(
		UUID id,
		EnumDetailDto commentType,
		String body,
		boolean isFromRequester,
		boolean authorIsAgent,
		UserReferenceDto author,
		AuditMetadataDto audit,
		Instant createdAt) {}
