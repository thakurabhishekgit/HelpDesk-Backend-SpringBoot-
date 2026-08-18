package com.newmark.ehts.dto.ai;

import java.time.Instant;
import java.util.UUID;

public record LlmPublicTicketContextDto(
		UUID id,
		String ticketNumber,
		String subject,
		String description,
		String departmentName,
		String categoryName,
		String status,
		Instant createdAt,
		LlmLinkedIncidentContextDto linkedIncident) {}
