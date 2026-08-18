package com.newmark.ehts.dto.user;

import com.newmark.ehts.dto.common.EnumDetailDto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record UserSummaryDetailDto(
		UUID id,
		String email,
		String displayName,
		EnumDetailDto requesterRoleTier,
		List<String> activeRoles,
		boolean isActive,
		Instant lastLoginAt,
		Instant createdAt) {}
