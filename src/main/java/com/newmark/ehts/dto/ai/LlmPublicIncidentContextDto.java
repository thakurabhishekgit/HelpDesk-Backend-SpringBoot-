package com.newmark.ehts.dto.ai;

import java.time.Instant;
import java.util.UUID;

public record LlmPublicIncidentContextDto(
		UUID id,
		String incidentNumber,
		String title,
		String description,
		String departmentName,
		String status,
		String severity,
		Instant createdAt) {}
