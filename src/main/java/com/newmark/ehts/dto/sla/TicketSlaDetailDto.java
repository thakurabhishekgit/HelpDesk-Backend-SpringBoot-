package com.newmark.ehts.dto.sla;

import java.util.List;
import java.util.UUID;

public record TicketSlaDetailDto(
		UUID ticketId, UUID slaPolicyId, String slaPolicyName, List<TicketSlaClockDetailDto> clocks) {}
