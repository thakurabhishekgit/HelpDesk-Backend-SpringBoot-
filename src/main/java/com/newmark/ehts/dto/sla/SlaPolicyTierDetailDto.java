package com.newmark.ehts.dto.sla;

import com.newmark.ehts.dto.common.EnumDetailDto;

import java.util.UUID;

public record SlaPolicyTierDetailDto(
		UUID id,
		EnumDetailDto requesterRoleTier,
		EnumDetailDto priority,
		int firstResponseMinutes,
		int resolutionMinutes) {}
