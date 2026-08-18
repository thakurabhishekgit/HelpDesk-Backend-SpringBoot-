package com.newmark.ehts.dto.ai;

import com.newmark.ehts.dto.common.EnumDetailDto;

import java.util.UUID;

public record TicketClassificationResultDto(
		boolean enabled,
		UUID departmentId,
		String departmentName,
		UUID categoryId,
		String categoryName,
		UUID subCategoryId,
		String subCategoryName,
		EnumDetailDto priority,
		EnumDetailDto visibility,
		int confidencePercent,
		String confidenceLevel,
		String reason) {}
