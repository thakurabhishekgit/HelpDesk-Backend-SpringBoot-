package com.newmark.ehts.dto.sla;

import com.newmark.ehts.dto.common.EnumDetailDto;

import java.time.Instant;
import java.util.UUID;

public record TicketSlaClockDetailDto(
		UUID id,
		EnumDetailDto metricType,
		EnumDetailDto status,
		Instant startedAt,
		Instant dueAt,
		Instant pausedAt,
		Instant completedAt,
		int totalPausedMinutes,
		boolean isBreached,
		int elapsedMinutes,
		int remainingMinutes,
		int percentElapsed,
		boolean isInWarning) {}
