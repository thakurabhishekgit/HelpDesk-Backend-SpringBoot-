package com.newmark.ehts.dto.ai;

import java.util.List;

public record DuplicateTicketDetectionResultDto(
		boolean enabled,
		String detectionMode,
		List<SimilarTicketDto> similarTickets,
		List<SimilarIncidentDto> similarIncidents) {}
