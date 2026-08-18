package com.newmark.ehts.dto.incident;

import com.newmark.ehts.dto.common.EnumDetailDto;
import com.newmark.ehts.dto.ticket.CategoryReferenceDto;
import com.newmark.ehts.dto.ticket.DepartmentReferenceDto;
import com.newmark.ehts.dto.ticket.SubCategoryReferenceDto;
import com.newmark.ehts.dto.ticket.UserReferenceDto;

import java.time.Instant;
import java.util.UUID;

public record LinkedTicketSummaryDto(
		UUID ticketId,
		String ticketNumber,
		String subject,
		EnumDetailDto status,
		EnumDetailDto priority,
		String linkReason,
		Instant linkedAt,
		Instant createdAt,
		UserReferenceDto requester,
		DepartmentReferenceDto assignedDepartment,
		CategoryReferenceDto category,
		SubCategoryReferenceDto subCategory,
		UserReferenceDto assignedTo) {}
