package com.newmark.ehts.dto.incident;

import com.newmark.ehts.dto.common.EnumDetailDto;
import com.newmark.ehts.dto.ticket.DepartmentReferenceDto;
import com.newmark.ehts.dto.ticket.UserReferenceDto;

import java.time.Instant;
import java.util.UUID;

public record IncidentSummaryDetailDto(
		UUID id,
		String incidentNumber,
		String title,
		String description,
		EnumDetailDto status,
		EnumDetailDto severity,
		EnumDetailDto visibility,
		DepartmentReferenceDto ownerDepartment,
		UserReferenceDto assignedTo,
		int affectedUsersCount,
		int linkedTicketCount,
		boolean isUserAffected,
		Instant createdAt,
		Instant resolvedAt) {}
