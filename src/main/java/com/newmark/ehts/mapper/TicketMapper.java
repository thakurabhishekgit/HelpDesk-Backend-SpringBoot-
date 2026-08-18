package com.newmark.ehts.mapper;

import com.newmark.ehts.domain.entity.Category;
import com.newmark.ehts.domain.entity.Department;
import com.newmark.ehts.domain.entity.Incident;
import com.newmark.ehts.domain.entity.SlaEvent;
import com.newmark.ehts.domain.entity.SubCategory;
import com.newmark.ehts.domain.entity.Ticket;
import com.newmark.ehts.domain.entity.TicketAttachment;
import com.newmark.ehts.domain.entity.TicketComment;
import com.newmark.ehts.domain.entity.TicketEmailMessage;
import com.newmark.ehts.domain.entity.TicketFollower;
import com.newmark.ehts.domain.entity.TicketHistory;
import com.newmark.ehts.domain.entity.User;
import com.newmark.ehts.domain.enums.UserRole;
import com.newmark.ehts.dto.common.AuditMetadataDto;
import com.newmark.ehts.dto.common.EnumDetailDto;
import com.newmark.ehts.dto.ticket.LinkedIncidentReferenceDto;
import com.newmark.ehts.dto.ticket.TicketActivityItemDto;
import com.newmark.ehts.dto.ticket.TicketAttachmentDetailDto;
import com.newmark.ehts.dto.ticket.TicketCommentDetailDto;
import com.newmark.ehts.dto.ticket.TicketDetailDto;
import com.newmark.ehts.dto.ticket.TicketEmailActivityItemDto;
import com.newmark.ehts.dto.ticket.TicketFollowerDetailDto;
import com.newmark.ehts.dto.ticket.TicketHistoryDetailDto;
import com.newmark.ehts.dto.ticket.TicketSummaryDetailDto;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Component
public class TicketMapper {
	private final ReferenceMapper refs;

	public TicketMapper(ReferenceMapper refs) {
		this.refs = refs;
	}

	public TicketSummaryDetailDto toSummary(
			Ticket ticket, Department department, User requester, User assignedTo, Category category, SubCategory subCategory) {
		return new TicketSummaryDetailDto(
				ticket.getId(),
				ticket.getTicketNumber(),
				ticket.getSubject(),
				ticket.getDescription(),
				EnumDetailDto.of(ticket.getStatus()),
				EnumDetailDto.of(ticket.getPriority()),
				EnumDetailDto.of(ticket.getVisibility()),
				EnumDetailDto.of(ticket.getSource()),
				refs.department(ticket.getAssignedDepartmentId(), department),
				refs.user(ticket.getRequesterId(), requester),
				EnumDetailDto.of(ticket.getRequesterRoleTierAtCreation()),
				refs.user(ticket.getAssignedToUserId(), assignedTo),
				ticket.getCreatedAt(),
				ticket.getResolvedAt(),
				ticket.getClosedAt(),
				refs.user(ticket.getResolvedByUserId(), null),
				refs.user(ticket.getClosedByUserId(), null),
				refs.category(category),
				refs.subCategory(subCategory));
	}

	public TicketDetailDto toDetail(
			Ticket ticket,
			Department department,
			User requester,
			User assignedTo,
			Category category,
			SubCategory subCategory,
			List<TicketCommentDetailDto> comments,
			List<TicketHistoryDetailDto> history,
			List<TicketAttachmentDetailDto> attachments,
			int followerCount,
			boolean followedByCurrentUser,
			Incident linkedIncident) {
		return new TicketDetailDto(
				ticket.getId(),
				ticket.getTicketNumber(),
				ticket.getSubject(),
				ticket.getDescription(),
				EnumDetailDto.of(ticket.getStatus()),
				EnumDetailDto.of(ticket.getPriority()),
				EnumDetailDto.of(ticket.getVisibility()),
				EnumDetailDto.of(ticket.getSource()),
				EnumDetailDto.of(ticket.getRequesterRoleTierAtCreation()),
				refs.user(ticket.getRequesterId(), requester),
				refs.department(ticket.getAssignedDepartmentId(), department),
				refs.user(ticket.getAssignedToUserId(), assignedTo),
				refs.category(category),
				refs.subCategory(subCategory),
				ticket.getCategoryId(),
				ticket.getSubCategoryId(),
				ticket.getResolutionNotes(),
				ticket.getResolvedAt(),
				ticket.getClosedAt(),
				refs.user(ticket.getResolvedByUserId(), null),
				refs.user(ticket.getClosedByUserId(), null),
				comments,
				history,
				attachments,
				followerCount,
				followedByCurrentUser,
				linkedIncident == null
						? null
						: new LinkedIncidentReferenceDto(linkedIncident.getId(), linkedIncident.getIncidentNumber()),
				AuditMetadataDto.from(ticket));
	}

	public TicketCommentDetailDto toComment(TicketComment comment, User author, Set<UserRole> authorRoles) {
		boolean agent = authorRoles.stream().anyMatch(UserRole::isAgent);
		return new TicketCommentDetailDto(
				comment.getId(),
				EnumDetailDto.of(comment.getCommentType()),
				comment.getBody(),
				comment.isFromRequester(),
				agent,
				refs.user(comment.getAuthorUserId(), author),
				AuditMetadataDto.from(comment),
				comment.getCreatedAt());
	}

	public TicketHistoryDetailDto toHistory(TicketHistory history, User changedBy) {
		return new TicketHistoryDetailDto(
				history.getId(),
				history.getFieldName(),
				history.getOldValue(),
				history.getNewValue(),
				refs.user(history.getChangedByUserId(), changedBy),
				history.getCreatedAt());
	}

	public TicketAttachmentDetailDto toAttachment(TicketAttachment attachment, User uploadedBy) {
		return new TicketAttachmentDetailDto(
				attachment.getId(),
				attachment.getFileName(),
				attachment.getContentType(),
				attachment.getFileSizeBytes(),
				attachment.getStorageProvider(),
				attachment.getStoragePath(),
				"/api/tickets/" + attachment.getTicketId() + "/attachments/" + attachment.getId() + "/content",
				refs.user(attachment.getUploadedByUserId(), uploadedBy),
				AuditMetadataDto.from(attachment),
				attachment.getCreatedAt());
	}

	public TicketFollowerDetailDto toFollower(TicketFollower follower, User user) {
		return new TicketFollowerDetailDto(follower.getId(), refs.user(follower.getUserId(), user), follower.getCreatedAt());
	}

	public TicketEmailActivityItemDto toEmail(TicketEmailMessage email, User triggeredBy) {
		return new TicketEmailActivityItemDto(
				email.getId(),
				EnumDetailDto.of(email.getKind()),
				email.getSubject(),
				email.getRecipientEmail(),
				email.getRecipientDisplayName(),
				email.getSummary(),
				email.isSucceeded(),
				email.getErrorMessage(),
				email.getOutlookWebLink(),
				refs.user(email.getTriggeredByUserId(), triggeredBy),
				email.getCreatedAt());
	}

	public TicketActivityItemDto toHistoryActivity(TicketHistory history, User actor) {
		return new TicketActivityItemDto(
				history.getId(),
				"history",
				history.getFieldName() + " changed",
				history.getNewValue(),
				refs.user(history.getChangedByUserId(), actor),
				history.getCreatedAt(),
				history.getFieldName(),
				null,
				null);
	}

	public TicketActivityItemDto toSlaActivity(SlaEvent event, UUID ticketId) {
		return new TicketActivityItemDto(
				event.getId(),
				"sla",
				event.getEventType().name(),
				event.getDetails(),
				null,
				event.getOccurredAt(),
				null,
				EnumDetailDto.of(event.getEventType()),
				null);
	}
}
