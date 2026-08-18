package com.newmark.ehts.dto.ai;

import com.newmark.ehts.dto.common.EnumDetailDto;

import java.util.UUID;

public record SimilarTicketDto(
		UUID id,
		String ticketNumber,
		String subject,
		EnumDetailDto status,
		String departmentName,
		String categoryName,
		int confidencePercent,
		String confidenceLevel,
		String matchSummary,
		UUID linkedIncidentId,
		String linkedIncidentNumber) {}
