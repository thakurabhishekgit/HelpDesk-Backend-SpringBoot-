package com.newmark.ehts.mapper;

import com.newmark.ehts.domain.entity.Category;
import com.newmark.ehts.domain.entity.Department;
import com.newmark.ehts.domain.entity.Incident;
import com.newmark.ehts.domain.entity.IncidentSubscriber;
import com.newmark.ehts.domain.entity.IncidentUpdate;
import com.newmark.ehts.domain.entity.SubCategory;
import com.newmark.ehts.domain.entity.Ticket;
import com.newmark.ehts.domain.entity.TicketIncidentLink;
import com.newmark.ehts.domain.entity.User;
import com.newmark.ehts.domain.enums.UserRole;
import com.newmark.ehts.dto.common.AuditMetadataDto;
import com.newmark.ehts.dto.common.EnumDetailDto;
import com.newmark.ehts.dto.incident.IncidentDetailDto;
import com.newmark.ehts.dto.incident.IncidentSourceTicketDto;
import com.newmark.ehts.dto.incident.IncidentSubscriberDetailDto;
import com.newmark.ehts.dto.incident.IncidentSummaryDetailDto;
import com.newmark.ehts.dto.incident.IncidentUpdateDetailDto;
import com.newmark.ehts.dto.incident.LinkedTicketSummaryDto;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class IncidentMapper {
	private final ReferenceMapper refs;

	public IncidentMapper(ReferenceMapper refs) {
		this.refs = refs;
	}

	public IncidentSummaryDetailDto toSummary(
			Incident incident, Department department, User assignedTo, int linkedCount, boolean userAffected) {
		return new IncidentSummaryDetailDto(
				incident.getId(),
				incident.getIncidentNumber(),
				incident.getTitle(),
				incident.getDescription(),
				EnumDetailDto.of(incident.getStatus()),
				EnumDetailDto.of(incident.getSeverity()),
				EnumDetailDto.of(incident.getVisibility()),
				refs.department(incident.getOwnerDepartmentId(), department),
				refs.user(incident.getAssignedToUserId(), assignedTo),
				incident.getAffectedUsersCount(),
				linkedCount,
				userAffected,
				incident.getCreatedAt(),
				incident.getResolvedAt());
	}

	public IncidentDetailDto toDetail(
			Incident incident,
			Department department,
			User assignedTo,
			int linkedCount,
			boolean userAffected,
			Ticket promotedFrom,
			User createdBy) {
		IncidentSourceTicketDto source = null;
		if (promotedFrom != null) {
			source = new IncidentSourceTicketDto(
					promotedFrom.getId(),
					promotedFrom.getTicketNumber(),
					refs.user(promotedFrom.getRequesterId(), promotedFrom.getRequester()));
		}
		return new IncidentDetailDto(
				incident.getId(),
				incident.getIncidentNumber(),
				incident.getTitle(),
				incident.getDescription(),
				EnumDetailDto.of(incident.getStatus()),
				EnumDetailDto.of(incident.getSeverity()),
				EnumDetailDto.of(incident.getVisibility()),
				refs.department(incident.getOwnerDepartmentId(), department),
				refs.user(incident.getAssignedToUserId(), assignedTo),
				null,
				null,
				incident.getAffectedUsersCount(),
				linkedCount,
				userAffected,
				source,
				incident.getIdentifiedAt(),
				incident.getResolvedAt(),
				incident.getClosedAt(),
				refs.user(incident.getCreatedBy(), createdBy),
				null,
				null,
				AuditMetadataDto.from(incident));
	}

	public IncidentUpdateDetailDto toUpdate(IncidentUpdate update, User author, Set<UserRole> authorRoles) {
		boolean agent = authorRoles.stream().anyMatch(UserRole::isAgent);
		return new IncidentUpdateDetailDto(
				update.getId(),
				update.getMessage(),
				update.isPublic(),
				EnumDetailDto.of(update.getStatusChange()),
				agent,
				refs.user(update.getAuthorUserId(), author),
				update.getCreatedAt());
	}

	public IncidentSubscriberDetailDto toSubscriber(IncidentSubscriber subscriber, User user) {
		return new IncidentSubscriberDetailDto(
				subscriber.getId(),
				refs.user(subscriber.getUserId(), user),
				subscriber.isAffected(),
				subscriber.getSubscribedAt(),
				subscriber.getSourceTicketId());
	}

	public LinkedTicketSummaryDto toLinkedTicket(
			TicketIncidentLink link,
			Ticket ticket,
			User requester,
			Department department,
			Category category,
			SubCategory subCategory,
			User assignedTo) {
		return new LinkedTicketSummaryDto(
				ticket.getId(),
				ticket.getTicketNumber(),
				ticket.getSubject(),
				EnumDetailDto.of(ticket.getStatus()),
				EnumDetailDto.of(ticket.getPriority()),
				link.getLinkReason(),
				link.getCreatedAt(),
				ticket.getCreatedAt(),
				refs.user(ticket.getRequesterId(), requester),
				refs.department(ticket.getAssignedDepartmentId(), department),
				refs.category(category),
				refs.subCategory(subCategory),
				refs.user(ticket.getAssignedToUserId(), assignedTo));
	}
}
