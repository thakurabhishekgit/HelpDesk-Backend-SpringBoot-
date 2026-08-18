package com.newmark.ehts.dto.sla;

import com.newmark.ehts.dto.common.AuditMetadataDto;

import java.util.List;
import java.util.UUID;

public record SlaPolicyDetailDto(
		UUID id,
		String name,
		String description,
		boolean isDefault,
		boolean isActive,
		int warningThresholdPercent,
		List<SlaPolicyTierDetailDto> tiers,
		AuditMetadataDto audit) {}
