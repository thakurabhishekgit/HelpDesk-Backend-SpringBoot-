package com.newmark.ehts.dto.ticket;

import com.newmark.ehts.dto.common.EnumDetailDto;

import java.time.Instant;
import java.util.UUID;

public record TicketSummaryDetailDto(
		UUID id,
		String ticketNumber,
		String subject,
		String description,
		EnumDetailDto status,
		EnumDetailDto priority,
		EnumDetailDto visibility,
		EnumDetailDto source,
		DepartmentReferenceDto assignedDepartment,
		UserReferenceDto requester,
		EnumDetailDto requesterRoleTierAtCreation,
		UserReferenceDto assignedTo,
		Instant createdAt,
		Instant resolvedAt,
		Instant closedAt,
		UserReferenceDto resolvedBy,
		UserReferenceDto closedBy,
		CategoryReferenceDto category,
		SubCategoryReferenceDto subCategory) {}
