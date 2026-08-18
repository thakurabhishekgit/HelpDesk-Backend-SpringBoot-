package com.newmark.ehts.service;

import com.newmark.ehts.domain.entity.Entities;
import com.newmark.ehts.domain.enums.AppEnums;
import com.newmark.ehts.dto.common.DtoModels;
import com.newmark.ehts.repository.*;
import com.newmark.ehts.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.function.Predicate;

@Service
public class IncidentService {
	private final IncidentRepository incidents;
	private final IncidentUpdateRepository updates;
	private final IncidentSubscriberRepository subscribers;
	private final TicketIncidentLinkRepository links;
	private final TicketRepository tickets;
	private final UserRepository users;
	private final DepartmentRepository departments;
	private final CurrentUser current;

	public IncidentService(
			IncidentRepository incidents,
			IncidentUpdateRepository updates,
			IncidentSubscriberRepository subscribers,
			TicketIncidentLinkRepository links,
			TicketRepository tickets,
			UserRepository users,
			DepartmentRepository departments,
			CurrentUser current) {
		this.incidents = incidents;
		this.updates = updates;
		this.subscribers = subscribers;
		this.links = links;
		this.tickets = tickets;
		this.users = users;
		this.departments = departments;
		this.current = current;
	}

	public DtoModels.PagedResultDto<Map<String, Object>> list(
			int skip, int take, AppEnums.IncidentStatus status, AppEnums.IncidentSeverity severity, Boolean activeOnly) {
		return list(
				i -> i.getVisibility() == AppEnums.TicketVisibility.Public
						&& (status == null || i.getStatus() == status)
						&& (severity == null || i.getSeverity() == severity)
						&& (!Boolean.TRUE.equals(activeOnly) || (i.getStatus() != null && i.getStatus().getValue() < 5)),
				skip,
				take);
	}

	public Map<String, Object> get(UUID id) {
		return detail(require(id));
	}

	@Transactional
	public Map<String, Object> create(
			String title,
			String description,
			AppEnums.IncidentSeverity severity,
			UUID dept,
			UUID assigned,
			AppEnums.TicketVisibility visibility) {
		var u = users.findById(current.id()).orElseThrow();
		var i = new Entities.Incident();
		i.setOrganizationId(u.getOrganizationId());
		i.setIncidentNumber("INC-" + Instant.now().toEpochMilli());
		i.setTitle(title);
		i.setDescription(description);
		i.setSeverity(severity);
		i.setOwnerDepartmentId(dept);
		i.setAssignedToUserId(assigned);
		i.setVisibility(visibility);
		i.setIdentifiedAt(Instant.now());
		i.setCreatedBy(u.getId());
		return detail(incidents.save(i));
	}

	@Transactional
	public Map<String, Object> update(
			UUID id,
			String title,
			String description,
			AppEnums.IncidentSeverity severity,
			UUID dept,
			UUID assigned,
			AppEnums.TicketVisibility visibility) {
		var i = require(id);
		i.setTitle(title);
		i.setDescription(description);
		i.setSeverity(severity);
		i.setOwnerDepartmentId(dept);
		i.setAssignedToUserId(assigned);
		i.setVisibility(visibility);
		i.touch(current.id());
		return detail(incidents.save(i));
	}

	@Transactional
	public Map<String, Object> status(UUID id, AppEnums.IncidentStatus status) {
		var i = require(id);
		i.setStatus(status);
		if (status == AppEnums.IncidentStatus.Resolved) i.setResolvedAt(Instant.now());
		if (status == AppEnums.IncidentStatus.Closed) i.setClosedAt(Instant.now());
		i.touch(current.id());
		return detail(incidents.save(i));
	}

	@Transactional
	public Map<String, Object> subscribe(UUID id, UUID sourceTicket) {
		var i = require(id);
		var found = subscribers.findAll().stream()
				.filter(s -> s.getIncidentId().equals(id) && s.getUserId().equals(current.id()))
				.findFirst();
		if (found.isPresent()) return EntityViews.of(found.get());
		var s = new Entities.IncidentSubscriber();
		s.setOrganizationId(i.getOrganizationId());
		s.setIncidentId(id);
		s.setUserId(current.id());
		s.setAffected(true);
		s.setSubscribedAt(Instant.now());
		s.setSourceTicketId(sourceTicket);
		s.setCreatedBy(current.id());
		return EntityViews.of(subscribers.save(s));
	}

	@Transactional
	public void unsubscribe(UUID id) {
		subscribers.findAll().stream()
				.filter(s -> s.getIncidentId().equals(id) && s.getUserId().equals(current.id()))
				.forEach(s -> {
					s.softDelete(current.id());
					subscribers.save(s);
				});
	}

	public DtoModels.PagedResultDto<Map<String, Object>> subscribed(int skip, int take) {
		UUID me = current.id();
		Set<UUID> ids = subscribers.findAll().stream()
				.filter(s -> s.getUserId().equals(me))
				.map(Entities.IncidentSubscriber::getIncidentId)
				.collect(java.util.stream.Collectors.toSet());
		return list(i -> ids.contains(i.getId()), skip, take);
	}

	public Map<String, Object> mySummary() {
		UUID me = current.id();
		long subscribed = subscribers.findAll().stream().filter(s -> s.getUserId().equals(me)).count();
		long active = subscribers.findAll().stream()
				.filter(s -> s.getUserId().equals(me))
				.map(Entities.IncidentSubscriber::getIncidentId)
				.distinct()
				.filter(id -> incidents.findById(id).map(i -> i.getStatus() != null && i.getStatus().getValue() < 5).orElse(false))
				.count();
		return Map.of("subscribed", subscribed, "active", active);
	}

	public DtoModels.PagedResultDto<Map<String, Object>> updates(UUID id, int skip, int take) {
		require(id);
		return page(updates.findAll().stream().filter(u -> u.getIncidentId().equals(id)).map(EntityViews::of).toList(), skip, take);
	}

	@Transactional
	public Map<String, Object> addUpdate(UUID id, String message, boolean isPublic, AppEnums.IncidentStatus statusChange) {
		var i = require(id);
		var u = new Entities.IncidentUpdate();
		u.setOrganizationId(i.getOrganizationId());
		u.setIncidentId(id);
		u.setMessage(message);
		u.setPublic(isPublic);
		u.setStatusChange(statusChange);
		u.setAuthorUserId(current.id());
		u.setCreatedBy(current.id());
		if (statusChange != null) status(id, statusChange);
		return EntityViews.of(updates.save(u));
	}

	public DtoModels.PagedResultDto<Map<String, Object>> subscribers(UUID id, int skip, int take) {
		require(id);
		return page(subscribers.findAll().stream().filter(s -> s.getIncidentId().equals(id)).map(EntityViews::of).toList(), skip, take);
	}

	public DtoModels.PagedResultDto<Map<String, Object>> linked(UUID id, int skip, int take) {
		require(id);
		Set<UUID> ids = links.findAll().stream()
				.filter(l -> l.getIncidentId().equals(id))
				.map(Entities.TicketIncidentLink::getTicketId)
				.collect(java.util.stream.Collectors.toSet());
		return page(tickets.findAll().stream().filter(t -> ids.contains(t.getId())).map(EntityViews::of).toList(), skip, take);
	}

	@Transactional
	public Map<String, Object> link(UUID id, UUID ticket, String reason) {
		var i = require(id);
		var t = tickets.findById(ticket).orElseThrow();
		if (links.findAll().stream().anyMatch(l -> l.getIncidentId().equals(id) && l.getTicketId().equals(ticket))) {
			throw new IllegalStateException("Ticket is already linked.");
		}
		var l = new Entities.TicketIncidentLink();
		l.setOrganizationId(i.getOrganizationId());
		l.setIncidentId(id);
		l.setTicketId(ticket);
		l.setLinkReason(reason);
		l.setCreatedBy(current.id());
		links.save(l);
		return EntityViews.of(t);
	}

	@Transactional
	public void unlink(UUID id, UUID ticket) {
		var l = links.findAll().stream()
				.filter(x -> x.getIncidentId().equals(id) && x.getTicketId().equals(ticket))
				.findFirst()
				.orElseThrow();
		l.softDelete(current.id());
		links.save(l);
	}

	@Transactional
	public Map<String, Object> promote(UUID ticket) {
		var t = tickets.findById(ticket).orElseThrow();
		if (links.findAll().stream().anyMatch(l -> l.getTicketId().equals(ticket))) {
			throw new IllegalStateException("Ticket is already linked to an incident.");
		}
		var result = create(
				t.getSubject(),
				t.getDescription(),
				AppEnums.IncidentSeverity.Medium,
				t.getAssignedDepartmentId(),
				t.getAssignedToUserId(),
				t.getVisibility());
		link((UUID) result.get("id"), ticket, "Promoted from ticket");
		return result;
	}

	private Entities.Incident require(UUID id) {
		return incidents.findById(id).orElseThrow(() -> new NoSuchElementException("Incident not found."));
	}

	private Map<String, Object> detail(Entities.Incident i) {
		var m = summary(i);
		m.put(
				"updates",
				updates.findAll().stream().filter(u -> u.getIncidentId().equals(i.getId())).map(EntityViews::of).toList());
		return m;
	}

	private DtoModels.PagedResultDto<Map<String, Object>> list(Predicate<Entities.Incident> p, int skip, int take) {
		return page(incidents.findAll().stream().filter(p).map(this::summary).toList(), skip, take);
	}

	/** Shape closer to .NET IncidentSummaryDetailDto — includes ownerDepartment for the SPA. */
	private Map<String, Object> summary(Entities.Incident i) {
		Map<String, Object> m = EntityViews.of(i);
		m.put("ownerDepartment", departmentRef(i.getOwnerDepartmentId()));
		m.put("assignedTo", userRef(i.getAssignedToUserId()));
		long linked = links.findAll().stream().filter(l -> l.getIncidentId().equals(i.getId())).count();
		m.put("linkedTicketCount", linked);
		boolean affected = subscribers.findAll().stream()
				.anyMatch(s -> s.getIncidentId().equals(i.getId()) && s.getUserId().equals(current.id()));
		m.put("isUserAffected", affected);
		return m;
	}

	private DtoModels.DeptRefDto departmentRef(UUID departmentId) {
		if (departmentId == null) {
			return null;
		}
		return departments
				.findById(departmentId)
				.map(d -> new DtoModels.DeptRefDto(d.getId(), d.getName(), DtoModels.EnumDetailDto.of(d.getCode())))
				.orElse(new DtoModels.DeptRefDto(departmentId, "Unknown", null));
	}

	private DtoModels.UserRefDto userRef(UUID userId) {
		if (userId == null) {
			return null;
		}
		return users.findById(userId)
				.map(u -> new DtoModels.UserRefDto(u.getId(), u.getEmail(), u.getDisplayName()))
				.orElse(null);
	}

	private <T> DtoModels.PagedResultDto<T> page(List<T> all, int skip, int take) {
		int from = Math.min(Math.max(skip, 0), all.size());
		int to = Math.min(from + Math.clamp(take, 1, 100), all.size());
		return DtoModels.PagedResultDto.of(all.subList(from, to), all.size(), skip, take);
	}
}
