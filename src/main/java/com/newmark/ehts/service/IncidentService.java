package com.newmark.ehts.service;

import com.newmark.ehts.domain.entity.Incident;
import com.newmark.ehts.domain.entity.IncidentSubscriber;
import com.newmark.ehts.domain.entity.IncidentUpdate;
import com.newmark.ehts.domain.entity.Ticket;
import com.newmark.ehts.domain.entity.TicketIncidentLink;
import com.newmark.ehts.domain.enums.IncidentSeverity;
import com.newmark.ehts.domain.enums.IncidentStatus;
import com.newmark.ehts.domain.enums.TicketVisibility;
import com.newmark.ehts.domain.enums.UserRole;
import com.newmark.ehts.dto.common.PagedResultDto;
import com.newmark.ehts.dto.incident.CreateIncidentRequest;
import com.newmark.ehts.dto.incident.CreateIncidentUpdateRequest;
import com.newmark.ehts.dto.incident.IncidentDetailDto;
import com.newmark.ehts.dto.incident.IncidentSubscriberDetailDto;
import com.newmark.ehts.dto.incident.IncidentSummaryDetailDto;
import com.newmark.ehts.dto.incident.IncidentUpdateDetailDto;
import com.newmark.ehts.dto.incident.LinkTicketToIncidentRequest;
import com.newmark.ehts.dto.incident.LinkedTicketSummaryDto;
import com.newmark.ehts.dto.incident.MyIncidentsSummaryDetailDto;
import com.newmark.ehts.dto.incident.SubscribeIncidentRequest;
import com.newmark.ehts.dto.incident.UpdateIncidentRequest;
import com.newmark.ehts.dto.incident.UpdateIncidentStatusRequest;
import com.newmark.ehts.mapper.IncidentMapper;
import com.newmark.ehts.repository.CategoryRepository;
import com.newmark.ehts.repository.DepartmentRepository;
import com.newmark.ehts.repository.IncidentRepository;
import com.newmark.ehts.repository.IncidentSubscriberRepository;
import com.newmark.ehts.repository.IncidentUpdateRepository;
import com.newmark.ehts.repository.SubCategoryRepository;
import com.newmark.ehts.repository.TicketIncidentLinkRepository;
import com.newmark.ehts.repository.TicketRepository;
import com.newmark.ehts.repository.UserRepository;
import com.newmark.ehts.repository.UserRoleAssignmentRepository;
import com.newmark.ehts.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
public class IncidentService {
	private final IncidentRepository incidents;
	private final IncidentUpdateRepository updates;
	private final IncidentSubscriberRepository subscribers;
	private final TicketIncidentLinkRepository links;
	private final TicketRepository tickets;
	private final UserRepository users;
	private final UserRoleAssignmentRepository roles;
	private final DepartmentRepository departments;
	private final CategoryRepository categories;
	private final SubCategoryRepository subCategories;
	private final CurrentUser current;
	private final IncidentMapper mapper;

	public IncidentService(
			IncidentRepository incidents,
			IncidentUpdateRepository updates,
			IncidentSubscriberRepository subscribers,
			TicketIncidentLinkRepository links,
			TicketRepository tickets,
			UserRepository users,
			UserRoleAssignmentRepository roles,
			DepartmentRepository departments,
			CategoryRepository categories,
			SubCategoryRepository subCategories,
			CurrentUser current,
			IncidentMapper mapper) {
		this.incidents = incidents;
		this.updates = updates;
		this.subscribers = subscribers;
		this.links = links;
		this.tickets = tickets;
		this.users = users;
		this.roles = roles;
		this.departments = departments;
		this.categories = categories;
		this.subCategories = subCategories;
		this.current = current;
		this.mapper = mapper;
	}

	public PagedResultDto<IncidentSummaryDetailDto> list(
			int skip, int take, IncidentStatus status, IncidentSeverity severity, Boolean activeOnly) {
		return list(
				i -> i.getVisibility() == TicketVisibility.Public
						&& (status == null || i.getStatus() == status)
						&& (severity == null || i.getSeverity() == severity)
						&& (!Boolean.TRUE.equals(activeOnly) || i.getStatus().isActive()),
				skip,
				take);
	}

	public IncidentDetailDto get(UUID id) {
		return detail(require(id));
	}

	@Transactional
	public IncidentDetailDto create(CreateIncidentRequest request) {
		var user = users.findById(current.id()).orElseThrow();
		departments.findById(request.ownerDepartmentId()).orElseThrow();
		var incident = new Incident();
		incident.setOrganizationId(user.getOrganizationId());
		incident.setIncidentNumber("INC-" + Instant.now().toEpochMilli());
		incident.setTitle(request.title());
		incident.setDescription(request.description());
		incident.setSeverity(request.severity());
		incident.setOwnerDepartmentId(request.ownerDepartmentId());
		incident.setAssignedToUserId(request.assignedToUserId());
		incident.setVisibility(request.visibility() == null ? TicketVisibility.Public : request.visibility());
		incident.setIdentifiedAt(Instant.now());
		incident.setCreatedBy(user.getId());
		return detail(incidents.save(incident));
	}

	@Transactional
	public IncidentDetailDto update(UUID id, UpdateIncidentRequest request) {
		var incident = require(id);
		incident.setTitle(request.title());
		incident.setDescription(request.description());
		incident.setSeverity(request.severity());
		incident.setOwnerDepartmentId(request.ownerDepartmentId());
		incident.setAssignedToUserId(request.assignedToUserId());
		incident.setVisibility(request.visibility());
		incident.touch(current.id());
		return detail(incidents.save(incident));
	}

	@Transactional
	public IncidentDetailDto status(UUID id, UpdateIncidentStatusRequest request) {
		return status(id, request.status());
	}

	@Transactional
	public IncidentSubscriberDetailDto subscribe(UUID id, SubscribeIncidentRequest request) {
		var incident = require(id);
		var existing = subscribers.findByIncidentIdAndUserId(id, current.id());
		if (existing.isPresent()) {
			return mapper.toSubscriber(existing.get(), users.findById(current.id()).orElse(null));
		}
		var subscriber = new IncidentSubscriber();
		subscriber.setOrganizationId(incident.getOrganizationId());
		subscriber.setIncidentId(id);
		subscriber.setUserId(current.id());
		subscriber.setAffected(true);
		subscriber.setSubscribedAt(Instant.now());
		subscriber.setSourceTicketId(request == null ? null : request.sourceTicketId());
		subscriber.setCreatedBy(current.id());
		incident.setAffectedUsersCount(incident.getAffectedUsersCount() + 1);
		incidents.save(incident);
		return mapper.toSubscriber(subscribers.save(subscriber), users.findById(current.id()).orElse(null));
	}

	@Transactional
	public void unsubscribe(UUID id) {
		subscribers.findByIncidentIdAndUserId(id, current.id()).ifPresent(subscriber -> {
			subscriber.softDelete(current.id());
			subscribers.save(subscriber);
			incidents.findById(id).ifPresent(incident -> {
				incident.setAffectedUsersCount(Math.max(0, incident.getAffectedUsersCount() - 1));
				incidents.save(incident);
			});
		});
	}

	public PagedResultDto<IncidentSummaryDetailDto> subscribed(int skip, int take) {
		UUID me = current.id();
		Set<UUID> ids = subscribers.findByUserId(me).stream()
				.map(IncidentSubscriber::getIncidentId)
				.collect(Collectors.toSet());
		return list(i -> ids.contains(i.getId()), skip, take);
	}

	public MyIncidentsSummaryDetailDto mySummary() {
		UUID me = current.id();
		var mine = subscribers.findByUserId(me);
		int subscribed = mine.size();
		int active = (int) mine.stream()
				.map(IncidentSubscriber::getIncidentId)
				.distinct()
				.filter(id -> incidents.findById(id).map(i -> i.getStatus().isActive()).orElse(false))
				.count();
		return new MyIncidentsSummaryDetailDto(subscribed, active);
	}

	public PagedResultDto<IncidentUpdateDetailDto> updates(UUID id, int skip, int take) {
		require(id);
		var items = updates.findByIncidentId(id).stream().map(this::toUpdate).toList();
		return PagedResultDto.slice(items, skip, take);
	}

	@Transactional
	public IncidentUpdateDetailDto addUpdate(UUID id, CreateIncidentUpdateRequest request) {
		var incident = require(id);
		var update = new IncidentUpdate();
		update.setOrganizationId(incident.getOrganizationId());
		update.setIncidentId(id);
		update.setMessage(request.message());
		update.setPublic(request.isPublic());
		update.setStatusChange(request.statusChange());
		update.setAuthorUserId(current.id());
		update.setCreatedBy(current.id());
		if (request.statusChange() != null) {
			status(id, request.statusChange());
		}
		return toUpdate(updates.save(update));
	}

	public PagedResultDto<IncidentSubscriberDetailDto> subscribers(UUID id, int skip, int take) {
		require(id);
		var items = subscribers.findByIncidentId(id).stream()
				.map(s -> mapper.toSubscriber(s, users.findById(s.getUserId()).orElse(null)))
				.toList();
		return PagedResultDto.slice(items, skip, take);
	}

	public PagedResultDto<LinkedTicketSummaryDto> linked(UUID id, int skip, int take) {
		require(id);
		var items = links.findByIncidentId(id).stream().map(this::toLinked).toList();
		return PagedResultDto.slice(items, skip, take);
	}

	@Transactional
	public LinkedTicketSummaryDto link(UUID id, UUID ticketId, LinkTicketToIncidentRequest request) {
		var incident = require(id);
		tickets.findById(ticketId).orElseThrow();
		if (links.findByIncidentIdAndTicketId(id, ticketId).isPresent()) {
			throw new IllegalStateException("Ticket is already linked.");
		}
		var link = new TicketIncidentLink();
		link.setOrganizationId(incident.getOrganizationId());
		link.setIncidentId(id);
		link.setTicketId(ticketId);
		link.setLinkReason(request == null ? null : request.linkReason());
		link.setCreatedBy(current.id());
		return toLinked(links.save(link));
	}

	@Transactional
	public void unlink(UUID id, UUID ticketId) {
		var link = links.findByIncidentIdAndTicketId(id, ticketId).orElseThrow();
		link.softDelete(current.id());
		links.save(link);
	}

	@Transactional
	public IncidentDetailDto promote(UUID ticketId) {
		var ticket = tickets.findById(ticketId).orElseThrow();
		if (!links.findByTicketId(ticketId).isEmpty()) {
			throw new IllegalStateException("Ticket is already linked to an incident.");
		}
		IncidentDetailDto created = create(new CreateIncidentRequest(
				ticket.getSubject(),
				ticket.getDescription(),
				IncidentSeverity.Medium,
				ticket.getAssignedDepartmentId(),
				ticket.getAssignedToUserId(),
				ticket.getVisibility()));
		link(created.id(), ticketId, new LinkTicketToIncidentRequest("Promoted from ticket"));
		return get(created.id());
	}

	private IncidentDetailDto status(UUID id, IncidentStatus status) {
		var incident = require(id);
		incident.setStatus(status);
		if (status == IncidentStatus.Resolved) {
			incident.setResolvedAt(Instant.now());
		}
		if (status == IncidentStatus.Closed) {
			incident.setClosedAt(Instant.now());
		}
		incident.touch(current.id());
		return detail(incidents.save(incident));
	}

	private Incident require(UUID id) {
		return incidents.findById(id).orElseThrow(() -> new NoSuchElementException("Incident not found."));
	}

	private IncidentDetailDto detail(Incident incident) {
		Ticket promotedFrom = links.findByIncidentId(incident.getId()).stream()
				.findFirst()
				.flatMap(link -> tickets.findById(link.getTicketId()))
				.orElse(null);
		return mapper.toDetail(
				incident,
				departments.findById(incident.getOwnerDepartmentId()).orElse(null),
				incident.getAssignedToUserId() == null ? null : users.findById(incident.getAssignedToUserId()).orElse(null),
				links.findByIncidentId(incident.getId()).size(),
				userAffected(incident.getId()),
				promotedFrom,
				users.findById(incident.getCreatedBy()).orElse(null));
	}

	private PagedResultDto<IncidentSummaryDetailDto> list(Predicate<Incident> filter, int skip, int take) {
		var items = incidents.findAll().stream().filter(filter).map(this::summary).toList();
		return PagedResultDto.slice(items, skip, take);
	}

	private IncidentSummaryDetailDto summary(Incident incident) {
		return mapper.toSummary(
				incident,
				departments.findById(incident.getOwnerDepartmentId()).orElse(null),
				incident.getAssignedToUserId() == null ? null : users.findById(incident.getAssignedToUserId()).orElse(null),
				links.findByIncidentId(incident.getId()).size(),
				userAffected(incident.getId()));
	}

	private IncidentUpdateDetailDto toUpdate(IncidentUpdate update) {
		Set<UserRole> authorRoles = roles.findByUserId(update.getAuthorUserId()).stream()
				.filter(r -> r.isCurrentlyActive())
				.map(r -> r.getRole())
				.collect(Collectors.toSet());
		return mapper.toUpdate(update, users.findById(update.getAuthorUserId()).orElse(null), authorRoles);
	}

	private LinkedTicketSummaryDto toLinked(TicketIncidentLink link) {
		Ticket ticket = tickets.findById(link.getTicketId()).orElseThrow();
		return mapper.toLinkedTicket(
				link,
				ticket,
				users.findById(ticket.getRequesterId()).orElse(null),
				departments.findById(ticket.getAssignedDepartmentId()).orElse(null),
				ticket.getCategoryId() == null ? null : categories.findById(ticket.getCategoryId()).orElse(null),
				ticket.getSubCategoryId() == null ? null : subCategories.findById(ticket.getSubCategoryId()).orElse(null),
				ticket.getAssignedToUserId() == null ? null : users.findById(ticket.getAssignedToUserId()).orElse(null));
	}

	private boolean userAffected(UUID incidentId) {
		return subscribers.findByIncidentIdAndUserId(incidentId, current.id()).isPresent();
	}
}
