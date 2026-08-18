package com.newmark.ehts.dto.ai;

import java.util.List;

public record LlmPublicIssuesContextDto(
		List<LlmPublicTicketContextDto> tickets, List<LlmPublicIncidentContextDto> incidents) {}
