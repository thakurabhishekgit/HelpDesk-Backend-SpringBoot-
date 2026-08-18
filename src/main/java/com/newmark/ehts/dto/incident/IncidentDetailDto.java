package com.newmark.ehts.dto.incident;

import com.newmark.ehts.dto.common.AuditMetadataDto;
import com.newmark.ehts.dto.common.EnumDetailDto;
import com.newmark.ehts.dto.ticket.CategoryReferenceDto;
import com.newmark.ehts.dto.ticket.DepartmentReferenceDto;
import com.newmark.ehts.dto.ticket.SubCategoryReferenceDto;
import com.newmark.ehts.dto.ticket.UserReferenceDto;

import java.time.Instant;
import java.util.UUID;

public record IncidentDetailDto(
		UUID id,
		String incidentNumber,
		String title,
		String description,
		EnumDetailDto status,
		EnumDetailDto severity,
		EnumDetailDto visibility,
		DepartmentReferenceDto ownerDepartment,
		UserReferenceDto assignedTo,
		CategoryReferenceDto category,
		SubCategoryReferenceDto subCategory,
		int affectedUsersCount,
		int linkedTicketCount,
		boolean isUserAffected,
		IncidentSourceTicketDto promotedFromTicket,
		Instant identifiedAt,
		Instant resolvedAt,
		Instant closedAt,
		UserReferenceDto createdByUser,
		UserReferenceDto resolvedByUser,
		UserReferenceDto closedByUser,
		AuditMetadataDto audit) {}
