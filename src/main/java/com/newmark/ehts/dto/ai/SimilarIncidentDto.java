package com.newmark.ehts.dto.ai;

import com.newmark.ehts.dto.common.EnumDetailDto;

import java.util.UUID;

public record SimilarIncidentDto(
		UUID id,
		String incidentNumber,
		String title,
		EnumDetailDto status,
		EnumDetailDto severity,
		String departmentName,
		int confidencePercent,
		String confidenceLevel,
		String matchSummary) {}
