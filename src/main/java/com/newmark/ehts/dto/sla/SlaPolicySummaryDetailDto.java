package com.newmark.ehts.dto.sla;

import com.newmark.ehts.dto.common.AuditMetadataDto;

import java.util.UUID;

public record SlaPolicySummaryDetailDto(
		UUID id, String name, boolean isDefault, boolean isActive, int tierCount, AuditMetadataDto audit) {}
