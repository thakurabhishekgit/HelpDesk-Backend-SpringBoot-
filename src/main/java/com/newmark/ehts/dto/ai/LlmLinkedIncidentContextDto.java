package com.newmark.ehts.dto.ai;

import java.util.UUID;

public record LlmLinkedIncidentContextDto(
		UUID id, String incidentNumber, String title, String departmentName, String status, String severity) {}
