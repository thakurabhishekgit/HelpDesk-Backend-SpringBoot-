package com.newmark.ehts.dto.sla;

import com.newmark.ehts.dto.common.EnumDetailDto;

import java.time.Instant;
import java.util.UUID;

public record SlaEventDetailDto(UUID id, EnumDetailDto eventType, Instant occurredAt, String details) {}
