package com.newmark.ehts.service;

import com.newmark.ehts.config.AppProperties;
import com.newmark.ehts.domain.entity.Entities;
import com.newmark.ehts.domain.enums.AppEnums;
import com.newmark.ehts.dto.common.DtoModels;
import com.newmark.ehts.repository.DepartmentRepository;
import com.newmark.ehts.repository.TicketAttachmentRepository;
import com.newmark.ehts.repository.TicketCommentRepository;
import com.newmark.ehts.repository.TicketFollowerRepository;
import com.newmark.ehts.repository.TicketHistoryRepository;
import com.newmark.ehts.repository.TicketRepository;
import com.newmark.ehts.repository.TicketSlaClockRepository;
import com.newmark.ehts.repository.UserRepository;
import com.newmark.ehts.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
public class TicketService {
	private final TicketRepository tickets;
	private final TicketCommentRepository comments;
	private final TicketHistoryRepository history;
	private final TicketAttachmentRepository attachments;
	private final TicketFollowerRepository followers;
	private final DepartmentRepository departments;
	private final UserRepository users;
	private final TicketSlaClockRepository clocks;
	private final CurrentUser current;
	private final AppProperties properties;

	public TicketService(
			TicketRepository tickets,
			TicketCommentRepository comments,
			TicketHistoryRepository history,
			TicketAttachmentRepository attachments,
			TicketFollowerRepository followers,
			DepartmentRepository departments,
			UserRepository users,
			TicketSlaClockRepository clocks,
			CurrentUser current,
			AppProperties properties) {
		this.tickets = tickets;
		this.comments = comments;
		this.history = history;
		this.attachments = attachments;
		this.followers = followers;
		this.departments = departments;
		this.users = users;
		this.clocks = clocks;
		this.current = current;
		this.properties = properties;
	}

	@Transactional
	public Map<String, Object> create(
			String subject,
			String description,
			AppEnums.TicketPriority priority,
			AppEnums.TicketVisibility visibility,
			UUID department,
			UUID category,
			UUID subCategory) {
		var requester = users.findById(current.id()).orElseThrow();
		departments.findById(department).orElseThrow();
		var ticket = new Entities.Ticket();
		ticket.setOrganizationId(requester.getOrganizationId());
		ticket.setTicketNumber("HD-" + Instant.now().toEpochMilli());
		ticket.setSubject(subject);
		ticket.setDescription(description);
		ticket.setPriority(priority);
		ticket.setVisibility(visibility);
		ticket.setSource(AppEnums.TicketSource.Portal);
		ticket.setRequesterId(requester.getId());
		ticket.setRequesterRoleTierAtCreation(requester.getRequesterRoleTier());
		ticket.setAssignedDepartmentId(department);
		ticket.setCategoryId(category);
		ticket.setSubCategoryId(subCategory);
		ticket.setCreatedBy(requester.getId());
		return detail(tickets.save(ticket));
	}

	public Map<String, Object> get(UUID id) {
		return detail(require(id));
	}

	public DtoModels.PagedResultDto<Map<String, Object>> my(int skip, int take) {
		UUID me = current.id();
		return list(ticket -> ticket.getRequesterId().equals(me), skip, take);
	}

	public DtoModels.PagedResultDto<Map<String, Object>> following(int skip, int take) {
		UUID me = current.id();
		Set<UUID> ids = followers.findAll().stream()
				.filter(follower -> follower.getUserId().equals(me))
				.map(Entities.TicketFollower::getTicketId)
				.collect(Collectors.toSet());
		return list(ticket -> ids.contains(ticket.getId()), skip, take);
	}

	public DtoModels.PagedResultDto<Map<String, Object>> all(
			int skip, int take, UUID dept, AppEnums.TicketStatus status) {
		return list(
				ticket -> (dept == null || dept.equals(ticket.getAssignedDepartmentId()))
						&& (status == null || status == ticket.getStatus()),
				skip,
				take);
	}

	public DtoModels.PagedResultDto<Map<String, Object>> unassigned(int skip, int take, UUID dept) {
		return list(
				ticket -> ticket.getAssignedToUserId() == null
						&& (dept == null || dept.equals(ticket.getAssignedDepartmentId())),
				skip,
				take);
	}

	public DtoModels.PagedResultDto<Map<String, Object>> mineQueue(int skip, int take) {
		UUID me = current.id();
		return list(ticket -> me.equals(ticket.getAssignedToUserId()), skip, take);
	}

	public DtoModels.PagedResultDto<Map<String, Object>> departmentQueue(UUID dept, int skip, int take) {
		return list(ticket -> dept.equals(ticket.getAssignedDepartmentId()), skip, take);
	}

	public DtoModels.PagedResultDto<Map<String, Object>> open(int skip, int take) {
		return list(ticket -> ticket.getStatus().isActive(), skip, take);
	}

	public DtoModels.PagedResultDto<Map<String, Object>> resolved(int skip, int take) {
		return list(
				ticket -> ticket.getStatus() == AppEnums.TicketStatus.Resolved
						|| ticket.getStatus() == AppEnums.TicketStatus.Closed,
				skip,
				take);
	}

	public DtoModels.PagedResultDto<Map<String, Object>> sla(boolean breached, int skip, int take) {
		Set<UUID> ids = clocks.findAll().stream()
				.filter(clock -> clock.isBreached() == breached)
				.map(Entities.TicketSlaClock::getTicketId)
				.collect(Collectors.toSet());
		return list(ticket -> ids.contains(ticket.getId()), skip, take);
	}

	public Map<String, Object> summary() {
		UUID me = current.id();
		long total = tickets.findAll().stream().filter(ticket -> ticket.getRequesterId().equals(me)).count();
		long active = tickets.findAll().stream()
				.filter(ticket -> ticket.getRequesterId().equals(me) && ticket.getStatus().isActive())
				.count();
		return Map.of("total", total, "active", active, "resolved", total - active);
	}

	public Map<String, Object> queueSummary() {
		var all = tickets.findAll();
		return Map.of(
				"unassigned", all.stream().filter(ticket -> ticket.getAssignedToUserId() == null).count(),
				"mine", all.stream().filter(ticket -> current.id().equals(ticket.getAssignedToUserId())).count(),
				"open", all.stream().filter(ticket -> ticket.getStatus().isActive()).count());
	}

	@Transactional
	public Map<String, Object> update(
			UUID id,
			String subject,
			String description,
			AppEnums.TicketPriority priority,
			AppEnums.TicketVisibility visibility,
			UUID category,
			UUID subCategory) {
		var ticket = require(id);
		ticket.setSubject(subject);
		ticket.setDescription(description);
		ticket.setPriority(priority);
		ticket.setVisibility(visibility);
		ticket.setCategoryId(category);
		ticket.setSubCategoryId(subCategory);
		ticket.touch(current.id());
		return detail(tickets.save(ticket));
	}

	@Transactional
	public Map<String, Object> status(UUID id, AppEnums.TicketStatus status, String notes) {
		var ticket = require(id);
		var old = ticket.getStatus();
		ticket.setStatus(status);
		ticket.setResolutionNotes(notes);
		if (status == AppEnums.TicketStatus.Resolved) {
			ticket.setResolvedAt(Instant.now());
			ticket.setResolvedByUserId(current.id());
		}
		if (status == AppEnums.TicketStatus.Closed) {
			ticket.setClosedAt(Instant.now());
			ticket.setClosedByUserId(current.id());
		}
		ticket.touch(current.id());
		record(ticket, "Status", old.name(), status.name());
		return detail(tickets.save(ticket));
	}

	@Transactional
	public Map<String, Object> assign(UUID id, UUID user, String reason) {
		users.findById(user).orElseThrow();
		var ticket = require(id);
		UUID old = ticket.getAssignedToUserId();
		ticket.setAssignedToUserId(user);
		ticket.touch(current.id());
		record(ticket, "AssignedToUserId", String.valueOf(old), user.toString());
		return detail(tickets.save(ticket));
	}

	@Transactional
	public Map<String, Object> transfer(UUID id, UUID dept, UUID category, UUID subCategory) {
		departments.findById(dept).orElseThrow();
		var ticket = require(id);
		ticket.setAssignedDepartmentId(dept);
		ticket.setAssignedToUserId(null);
		ticket.setCategoryId(category);
		ticket.setSubCategoryId(subCategory);
		ticket.touch(current.id());
		return detail(tickets.save(ticket));
	}

	@Transactional
	public Map<String, Object> unassign(UUID id) {
		var ticket = require(id);
		ticket.setAssignedToUserId(null);
		ticket.touch(current.id());
		return detail(tickets.save(ticket));
	}

	@Transactional
	public Map<String, Object> comment(UUID id, String body, AppEnums.CommentType type) {
		var ticket = require(id);
		var comment = new Entities.TicketComment();
		comment.setOrganizationId(ticket.getOrganizationId());
		comment.setTicketId(id);
		comment.setBody(body);
		comment.setCommentType(type);
		comment.setAuthorUserId(current.id());
		comment.setFromRequester(ticket.getRequesterId().equals(current.id()));
		comment.setCreatedBy(current.id());
		return EntityViews.of(comments.save(comment));
	}

	public DtoModels.PagedResultDto<Map<String, Object>> history(UUID id, int skip, int take) {
		require(id);
		return DtoModels.PagedResultDto.slice(
				history.findAll().stream()
						.filter(item -> item.getTicketId().equals(id))
						.map(EntityViews::of)
						.toList(),
				skip,
				take);
	}

	@Transactional
	public Map<String, Object> follow(UUID id) {
		var ticket = require(id);
		var existing = followers.findAll().stream()
				.filter(follower -> follower.getTicketId().equals(id) && follower.getUserId().equals(current.id()))
				.findFirst();
		if (existing.isPresent()) {
			return EntityViews.of(existing.get());
		}
		var follower = new Entities.TicketFollower();
		follower.setOrganizationId(ticket.getOrganizationId());
		follower.setTicketId(id);
		follower.setUserId(current.id());
		follower.setCreatedBy(current.id());
		return EntityViews.of(followers.save(follower));
	}

	@Transactional
	public void unfollow(UUID id) {
		require(id);
		followers.findAll().stream()
				.filter(follower -> follower.getTicketId().equals(id) && follower.getUserId().equals(current.id()))
				.forEach(follower -> {
					follower.softDelete(current.id());
					followers.save(follower);
				});
	}

	public List<Map<String, Object>> followers(UUID id) {
		require(id);
		return followers.findAll().stream()
				.filter(follower -> follower.getTicketId().equals(id))
				.map(EntityViews::of)
				.toList();
	}

	@Transactional
	public Map<String, Object> attachment(UUID id, String name, String type, long size) {
		var ticket = require(id);
		var attachment = new Entities.TicketAttachment();
		attachment.setOrganizationId(ticket.getOrganizationId());
		attachment.setTicketId(id);
		attachment.setFileName(name);
		attachment.setContentType(type);
		attachment.setFileSizeBytes(size);
		attachment.setStoragePath("stub://" + id + "/" + UUID.randomUUID());
		attachment.setUploadedByUserId(current.id());
		attachment.setCreatedBy(current.id());
		return EntityViews.of(attachments.save(attachment));
	}

	public List<Map<String, Object>> attachments(UUID id) {
		require(id);
		return attachments.findAll().stream()
				.filter(attachment -> attachment.getTicketId().equals(id))
				.map(EntityViews::of)
				.toList();
	}

	public Map<String, Object> attachment(UUID id, UUID attachment) {
		require(id);
		var item = attachments.findById(attachment).orElseThrow();
		if (!item.getTicketId().equals(id)) {
			throw new NoSuchElementException();
		}
		return EntityViews.of(item);
	}

	@Transactional
	public void deleteAttachment(UUID id, UUID attachment) {
		require(id);
		var item = attachments.findById(attachment).orElseThrow();
		if (!item.getTicketId().equals(id)) {
			throw new NoSuchElementException();
		}
		attachments.delete(item);
	}

	public Map<String, Object> duplicates(String subject, String description, UUID dept) {
		if (!properties.ai().duplicateTicketDetectionEnabled()) {
			return Map.of("enabled", false, "similarTickets", List.of());
		}
		Set<String> words = new HashSet<>(List.of((subject + " " + description).toLowerCase().split("\\W+")));
		var similar = tickets.findAll().stream()
				.filter(ticket -> dept == null || dept.equals(ticket.getAssignedDepartmentId()))
				.map(ticket -> Map.entry(
						ticket,
						Arrays.stream((ticket.getSubject() + " " + ticket.getDescription())
										.toLowerCase()
										.split("\\W+"))
								.filter(words::contains)
								.count()))
				.filter(entry -> entry.getValue() > 0)
				.sorted(Map.Entry.<Entities.Ticket, Long>comparingByValue().reversed())
				.limit(5)
				.map(entry -> {
					var view = EntityViews.of(entry.getKey());
					view.put("confidencePercent", Math.min(100, entry.getValue() * 20));
					return view;
				})
				.toList();
		return Map.of("enabled", true, "similarTickets", similar);
	}

	private void record(Entities.Ticket ticket, String field, String old, String value) {
		var historyItem = new Entities.TicketHistory();
		historyItem.setOrganizationId(ticket.getOrganizationId());
		historyItem.setTicketId(ticket.getId());
		historyItem.setFieldName(field);
		historyItem.setOldValue(old);
		historyItem.setNewValue(value);
		historyItem.setChangedByUserId(current.id());
		historyItem.setCreatedBy(current.id());
		history.save(historyItem);
	}

	private Entities.Ticket require(UUID id) {
		return tickets.findById(id).orElseThrow(() -> new NoSuchElementException("Ticket not found."));
	}

	private Map<String, Object> detail(Entities.Ticket ticket) {
		var view = summary(ticket);
		view.put(
				"comments",
				comments.findAll().stream()
						.filter(comment -> comment.getTicketId().equals(ticket.getId()))
						.map(EntityViews::of)
						.toList());
		view.put("attachments", attachments(ticket.getId()));
		return view;
	}

	private DtoModels.PagedResultDto<Map<String, Object>> list(
			Predicate<Entities.Ticket> filter, int skip, int take) {
		return DtoModels.PagedResultDto.slice(
				tickets.findAll().stream()
						.filter(filter)
						.sorted(Comparator.comparing(Entities.Ticket::getCreatedAt).reversed())
						.map(this::summary)
						.toList(),
				skip,
				take);
	}

	private Map<String, Object> summary(Entities.Ticket ticket) {
		Map<String, Object> view = EntityViews.of(ticket);
		view.put(
				"assignedDepartment",
				departments
						.findById(ticket.getAssignedDepartmentId())
						.map(department -> new DtoModels.DeptRefDto(
								department.getId(),
								department.getName(),
								DtoModels.EnumDetailDto.of(department.getCode())))
						.orElse(new DtoModels.DeptRefDto(ticket.getAssignedDepartmentId(), "Unknown", null)));
		view.put(
				"requester",
				users.findById(ticket.getRequesterId())
						.map(user -> new DtoModels.UserRefDto(user.getId(), user.getEmail(), user.getDisplayName()))
						.orElse(null));
		view.put(
				"assignedTo",
				ticket.getAssignedToUserId() == null
						? null
						: users.findById(ticket.getAssignedToUserId())
								.map(user -> new DtoModels.UserRefDto(
										user.getId(), user.getEmail(), user.getDisplayName()))
								.orElse(null));
		return view;
	}
}
