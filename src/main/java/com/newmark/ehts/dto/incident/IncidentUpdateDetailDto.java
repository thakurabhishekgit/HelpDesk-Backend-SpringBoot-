package com.newmark.ehts.dto.incident;

import com.newmark.ehts.dto.common.EnumDetailDto;
import com.newmark.ehts.dto.ticket.UserReferenceDto;

import java.time.Instant;
import java.util.UUID;

public record IncidentUpdateDetailDto(
		UUID id,
		String message,
		boolean isPublic,
		EnumDetailDto statusChange,
		boolean authorIsAgent,
		UserReferenceDto author,
		Instant createdAt) {}
