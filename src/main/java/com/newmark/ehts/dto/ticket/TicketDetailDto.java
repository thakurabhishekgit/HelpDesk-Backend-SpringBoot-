package com.newmark.ehts.dto.ticket;

import com.newmark.ehts.dto.common.AuditMetadataDto;
import com.newmark.ehts.dto.common.EnumDetailDto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TicketDetailDto(
		UUID id,
		String ticketNumber,
		String subject,
		String description,
		EnumDetailDto status,
		EnumDetailDto priority,
		EnumDetailDto visibility,
		EnumDetailDto source,
		EnumDetailDto requesterRoleTierAtCreation,
		UserReferenceDto requester,
		DepartmentReferenceDto assignedDepartment,
		UserReferenceDto assignedTo,
		CategoryReferenceDto category,
		SubCategoryReferenceDto subCategory,
		UUID categoryId,
		UUID subCategoryId,
		String resolutionNotes,
		Instant resolvedAt,
		Instant closedAt,
		UserReferenceDto resolvedBy,
		UserReferenceDto closedBy,
		List<TicketCommentDetailDto> comments,
		List<TicketHistoryDetailDto> history,
		List<TicketAttachmentDetailDto> attachments,
		int followerCount,
		boolean isFollowedByCurrentUser,
		LinkedIncidentReferenceDto linkedIncident,
		AuditMetadataDto audit) {}
