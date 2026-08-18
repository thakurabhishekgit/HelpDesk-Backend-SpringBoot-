package com.newmark.ehts.service;

import com.newmark.ehts.config.AppProperties;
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
import com.newmark.ehts.domain.entity.TicketSlaClock;
import com.newmark.ehts.domain.entity.User;
import com.newmark.ehts.domain.enums.CommentType;
import com.newmark.ehts.domain.enums.TicketEmailKind;
import com.newmark.ehts.domain.enums.TicketPriority;
import com.newmark.ehts.domain.enums.TicketSource;
import com.newmark.ehts.domain.enums.TicketStatus;
import com.newmark.ehts.domain.enums.TicketVisibility;
import com.newmark.ehts.domain.enums.UserRole;
import com.newmark.ehts.dto.ai.DuplicateTicketCheckRequest;
import com.newmark.ehts.dto.ai.DuplicateTicketDetectionResultDto;
import com.newmark.ehts.dto.ai.SimilarIncidentDto;
import com.newmark.ehts.dto.ai.SimilarTicketDto;
import com.newmark.ehts.dto.ai.TicketClassificationRequest;
import com.newmark.ehts.dto.common.EnumDetailDto;
import com.newmark.ehts.dto.common.PagedResultDto;
import com.newmark.ehts.dto.ticket.AddTicketCommentRequest;
import com.newmark.ehts.dto.ticket.AssignTicketRequest;
import com.newmark.ehts.dto.ticket.CreateTicketAttachmentRequest;
import com.newmark.ehts.dto.ticket.CreateTicketRequest;
import com.newmark.ehts.dto.ticket.DepartmentQueueCountDto;
import com.newmark.ehts.dto.ticket.OutlookLinkDto;
import com.newmark.ehts.dto.ticket.QueueSummaryDetailDto;
import com.newmark.ehts.dto.ticket.TicketActivityItemDto;
import com.newmark.ehts.dto.ticket.TicketAttachmentDetailDto;
import com.newmark.ehts.dto.ticket.TicketCommentDetailDto;
import com.newmark.ehts.dto.ticket.TicketDetailDto;
import com.newmark.ehts.dto.ticket.TicketEmailActivityItemDto;
import com.newmark.ehts.dto.ticket.TicketFollowerDetailDto;
import com.newmark.ehts.dto.ticket.TicketHistoryDetailDto;
import com.newmark.ehts.dto.ticket.TicketSummaryDetailDto;
import com.newmark.ehts.dto.ticket.TransferTicketDepartmentRequest;
import com.newmark.ehts.dto.ticket.UpdateTicketRequest;
import com.newmark.ehts.dto.ticket.UpdateTicketStatusRequest;
import com.newmark.ehts.dto.user.MyTicketSummaryDetailDto;
import com.newmark.ehts.mapper.TicketMapper;
import com.newmark.ehts.repository.CategoryRepository;
import com.newmark.ehts.repository.DepartmentRepository;
import com.newmark.ehts.repository.IncidentRepository;
import com.newmark.ehts.repository.SlaEventRepository;
import com.newmark.ehts.repository.SubCategoryRepository;
import com.newmark.ehts.repository.TicketAttachmentRepository;
import com.newmark.ehts.repository.TicketCommentRepository;
import com.newmark.ehts.repository.TicketEmailMessageRepository;
import com.newmark.ehts.repository.TicketFollowerRepository;
import com.newmark.ehts.repository.TicketHistoryRepository;
import com.newmark.ehts.repository.TicketIncidentLinkRepository;
import com.newmark.ehts.repository.TicketRepository;
import com.newmark.ehts.repository.TicketSlaClockRepository;
import com.newmark.ehts.repository.UserRepository;
import com.newmark.ehts.repository.UserRoleAssignmentRepository;
import com.newmark.ehts.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class TicketService {
	private final TicketRepository tickets;
	private final TicketCommentRepository comments;
	private final TicketHistoryRepository history;
	private final TicketAttachmentRepository attachments;
	private final TicketFollowerRepository followers;
	private final TicketEmailMessageRepository emails;
	private final DepartmentRepository departments;
	private final CategoryRepository categories;
	private final SubCategoryRepository subCategories;
	private final UserRepository users;
	private final UserRoleAssignmentRepository roles;
	private final TicketSlaClockRepository clocks;
	private final SlaEventRepository slaEvents;
	private final TicketIncidentLinkRepository links;
	private final IncidentRepository incidents;
	private final CurrentUser current;
	private final AppProperties properties;
	private final TicketMapper mapper;
	private final TicketClassificationService classification;
	private final UserService userSummary;

	public TicketService(
			TicketRepository tickets,
			TicketCommentRepository comments,
			TicketHistoryRepository history,
			TicketAttachmentRepository attachments,
			TicketFollowerRepository followers,
			TicketEmailMessageRepository emails,
			DepartmentRepository departments,
			CategoryRepository categories,
			SubCategoryRepository subCategories,
			UserRepository users,
			UserRoleAssignmentRepository roles,
			TicketSlaClockRepository clocks,
			SlaEventRepository slaEvents,
			TicketIncidentLinkRepository links,
			IncidentRepository incidents,
			CurrentUser current,
			AppProperties properties,
			TicketMapper mapper,
			TicketClassificationService classification,
			UserService userSummary) {
		this.tickets = tickets;
		this.comments = comments;
		this.history = history;
		this.attachments = attachments;
		this.followers = followers;
		this.emails = emails;
		this.departments = departments;
		this.categories = categories;
		this.subCategories = subCategories;
		this.users = users;
		this.roles = roles;
		this.clocks = clocks;
		this.slaEvents = slaEvents;
		this.links = links;
		this.incidents = incidents;
		this.current = current;
		this.properties = properties;
		this.mapper = mapper;
		this.classification = classification;
		this.userSummary = userSummary;
	}

	@Transactional
	public TicketDetailDto create(CreateTicketRequest request) {
		User requester = users.findById(current.id()).orElseThrow();
		var classified = classification.classify(new TicketClassificationRequest(request.subject(), request.description()));
		UUID departmentId = classified.departmentId();
		if (departmentId == null) {
			departmentId = departments.findAll().stream()
					.filter(Department::isActive)
					.findFirst()
					.orElseThrow(() -> new IllegalStateException("No active department is configured."))
					.getId();
		}
		departments.findById(departmentId).orElseThrow();
		var ticket = new Ticket();
		ticket.setOrganizationId(requester.getOrganizationId());
		ticket.setTicketNumber("HD-" + Instant.now().toEpochMilli());
		ticket.setSubject(request.subject().trim());
		ticket.setDescription(request.description().trim());
		ticket.setPriority(classified.priority() == null
				? TicketPriority.Medium
				: TicketPriority.create(classified.priority().name()));
		ticket.setVisibility(classified.visibility() == null
				? TicketVisibility.Private
				: TicketVisibility.create(classified.visibility().name()));
		ticket.setSource(TicketSource.Portal);
		ticket.setRequesterId(requester.getId());
		ticket.setRequesterRoleTierAtCreation(requester.getRequesterRoleTier());
		ticket.setAssignedDepartmentId(departmentId);
		ticket.setCategoryId(classified.categoryId());
		ticket.setSubCategoryId(classified.subCategoryId());
		ticket.setCreatedBy(requester.getId());
		tickets.save(ticket);
		recordEmail(ticket, TicketEmailKind.Created, requester, "Ticket created");
		return get(ticket.getId());
	}

	public TicketDetailDto get(UUID id) {
		return detail(require(id));
	}

	public PagedResultDto<TicketSummaryDetailDto> my(int skip, int take) {
		UUID me = current.id();
		return list(t -> t.getRequesterId().equals(me), skip, take);
	}

	public PagedResultDto<TicketSummaryDetailDto> byRequester(UUID requesterId, int skip, int take) {
		return list(t -> t.getRequesterId().equals(requesterId), skip, take);
	}

	public PagedResultDto<TicketSummaryDetailDto> following(int skip, int take) {
		UUID me = current.id();
		Set<UUID> ids = followers.findByUserId(me).stream().map(TicketFollower::getTicketId).collect(Collectors.toSet());
		return list(t -> ids.contains(t.getId()), skip, take);
	}

	public PagedResultDto<TicketSummaryDetailDto> all(int skip, int take, UUID dept, TicketStatus status) {
		return list(
				t -> (dept == null || dept.equals(t.getAssignedDepartmentId())) && (status == null || status == t.getStatus()),
				skip,
				take);
	}

	public PagedResultDto<TicketSummaryDetailDto> unassigned(int skip, int take, UUID dept) {
		return list(
				t -> t.getAssignedToUserId() == null && (dept == null || dept.equals(t.getAssignedDepartmentId())),
				skip,
				take);
	}

	public PagedResultDto<TicketSummaryDetailDto> mineQueue(int skip, int take) {
		UUID me = current.id();
		return list(t -> me.equals(t.getAssignedToUserId()), skip, take);
	}

	public PagedResultDto<TicketSummaryDetailDto> departmentQueue(UUID dept, int skip, int take) {
		return list(t -> dept.equals(t.getAssignedDepartmentId()), skip, take);
	}

	public PagedResultDto<TicketSummaryDetailDto> open(int skip, int take) {
		return list(t -> t.getStatus().isActive(), skip, take);
	}

	public PagedResultDto<TicketSummaryDetailDto> resolved(int skip, int take) {
		return list(t -> t.getStatus() == TicketStatus.Resolved || t.getStatus() == TicketStatus.Closed, skip, take);
	}

	public PagedResultDto<TicketSummaryDetailDto> sla(boolean breached, int skip, int take) {
		Set<UUID> ids = clocks.findByIsBreached(breached).stream()
				.map(TicketSlaClock::getTicketId)
				.collect(Collectors.toSet());
		return list(t -> ids.contains(t.getId()), skip, take);
	}

	public MyTicketSummaryDetailDto summary() {
		return userSummary.myTicketSummary();
	}

	public QueueSummaryDetailDto queueSummary() {
		var all = tickets.findAll();
		int unassigned = (int) all.stream().filter(t -> t.getAssignedToUserId() == null).count();
		int mine = (int) all.stream().filter(t -> current.id().equals(t.getAssignedToUserId())).count();
		int open = (int) all.stream().filter(t -> t.getStatus().isActive()).count();
		Set<UUID> breached = clocks.findByIsBreached(true).stream()
				.map(TicketSlaClock::getTicketId)
				.collect(Collectors.toSet());
		int slaBreach = (int) all.stream().filter(t -> breached.contains(t.getId())).count();
		var byDept = departments.findAll().stream()
				.map(d -> new DepartmentQueueCountDto(
						d.getId(),
						d.getName(),
						(int) all.stream()
								.filter(t -> d.getId().equals(t.getAssignedDepartmentId()) && t.getStatus().isActive())
								.count(),
						(int) all.stream()
								.filter(t -> d.getId().equals(t.getAssignedDepartmentId()) && t.getAssignedToUserId() == null)
								.count()))
				.toList();
		return new QueueSummaryDetailDto(unassigned, mine, open, slaBreach, slaBreach, 0, byDept);
	}

	@Transactional
	public TicketDetailDto update(UUID id, UpdateTicketRequest request) {
		var ticket = require(id);
		ticket.setSubject(request.subject());
		ticket.setDescription(request.description());
		ticket.setPriority(request.priority());
		ticket.setVisibility(request.visibility());
		ticket.setCategoryId(request.categoryId());
		ticket.setSubCategoryId(request.subCategoryId());
		ticket.touch(current.id());
		tickets.save(ticket);
		return get(id);
	}

	@Transactional
	public TicketDetailDto status(UUID id, UpdateTicketStatusRequest request) {
		var ticket = require(id);
		var old = ticket.getStatus();
		ticket.setStatus(request.status());
		ticket.setResolutionNotes(request.resolutionNotes());
		if (request.status() == TicketStatus.Resolved) {
			ticket.setResolvedAt(Instant.now());
			ticket.setResolvedByUserId(current.id());
		}
		if (request.status() == TicketStatus.Closed) {
			ticket.setClosedAt(Instant.now());
			ticket.setClosedByUserId(current.id());
		}
		ticket.touch(current.id());
		record(ticket, "Status", old.name(), request.status().name());
		tickets.save(ticket);
		recordEmail(
				ticket,
				request.status().isTerminal() ? TicketEmailKind.ResolvedOrClosed : TicketEmailKind.StatusChanged,
				users.findById(ticket.getRequesterId()).orElse(null),
				"Status " + request.status().name());
		return get(id);
	}

	@Transactional
	public TicketDetailDto assign(UUID id, AssignTicketRequest request) {
		User assignee = users.findById(request.assignedToUserId()).orElseThrow();
		var ticket = require(id);
		UUID old = ticket.getAssignedToUserId();
		ticket.setAssignedToUserId(request.assignedToUserId());
		ticket.touch(current.id());
		record(ticket, "AssignedToUserId", String.valueOf(old), request.assignedToUserId().toString());
		tickets.save(ticket);
		recordEmail(ticket, TicketEmailKind.AssignedToAgent, assignee, request.reason());
		return get(id);
	}

	@Transactional
	public TicketDetailDto transfer(UUID id, TransferTicketDepartmentRequest request) {
		departments.findById(request.assignedDepartmentId()).orElseThrow();
		var ticket = require(id);
		ticket.setAssignedDepartmentId(request.assignedDepartmentId());
		ticket.setAssignedToUserId(null);
		ticket.setCategoryId(request.categoryId());
		ticket.setSubCategoryId(request.subCategoryId());
		ticket.touch(current.id());
		tickets.save(ticket);
		return get(id);
	}

	@Transactional
	public TicketDetailDto unassign(UUID id) {
		var ticket = require(id);
		ticket.setAssignedToUserId(null);
		ticket.touch(current.id());
		tickets.save(ticket);
		return get(id);
	}

	@Transactional
	public TicketCommentDetailDto comment(UUID id, AddTicketCommentRequest request) {
		var ticket = require(id);
		CommentType type = request.commentType() == null ? CommentType.PublicReply : request.commentType();
		var comment = new TicketComment();
		comment.setOrganizationId(ticket.getOrganizationId());
		comment.setTicketId(id);
		comment.setBody(request.body());
		comment.setCommentType(type);
		comment.setAuthorUserId(current.id());
		comment.setFromRequester(ticket.getRequesterId().equals(current.id()));
		comment.setCreatedBy(current.id());
		comments.save(comment);
		return mapper.toComment(comment, users.findById(current.id()).orElse(null), activeRoles(current.id()));
	}

	public PagedResultDto<TicketHistoryDetailDto> history(UUID id, int skip, int take) {
		require(id);
		var items = history.findByTicketId(id).stream()
				.map(h -> mapper.toHistory(h, users.findById(h.getChangedByUserId()).orElse(null)))
				.toList();
		return PagedResultDto.slice(items, skip, take);
	}

	public List<TicketActivityItemDto> activity(UUID id) {
		require(id);
		var historyItems = history.findByTicketId(id).stream()
				.map(h -> mapper.toHistoryActivity(h, users.findById(h.getChangedByUserId()).orElse(null)));
		List<UUID> clockIds = clocks.findByTicketId(id).stream().map(TicketSlaClock::getId).toList();
		Stream<TicketActivityItemDto> slaItems = clockIds.isEmpty()
				? Stream.empty()
				: slaEvents.findByTicketSlaClockIdIn(clockIds).stream().map(e -> mapper.toSlaActivity(e, id));
		return Stream.concat(historyItems, slaItems)
				.sorted(Comparator.comparing(TicketActivityItemDto::occurredAt).reversed())
				.toList();
	}

	public List<TicketEmailActivityItemDto> emailActivity(UUID id) {
		require(id);
		return emails.findByTicketId(id).stream()
				.map(e -> mapper.toEmail(e, users.findById(e.getTriggeredByUserId()).orElse(null)))
				.toList();
	}

	public OutlookLinkDto outlookLink(UUID id, UUID emailId) {
		require(id);
		var email = emails.findById(emailId).orElseThrow();
		if (!email.getTicketId().equals(id)) {
			throw new NoSuchElementException();
		}
		return new OutlookLinkDto(email.getOutlookWebLink());
	}

	@Transactional
	public TicketFollowerDetailDto follow(UUID id) {
		var ticket = require(id);
		var existing = followers.findByTicketIdAndUserId(id, current.id());
		if (existing.isPresent()) {
			return mapper.toFollower(existing.get(), users.findById(current.id()).orElse(null));
		}
		var follower = new TicketFollower();
		follower.setOrganizationId(ticket.getOrganizationId());
		follower.setTicketId(id);
		follower.setUserId(current.id());
		follower.setCreatedBy(current.id());
		followers.save(follower);
		return mapper.toFollower(follower, users.findById(current.id()).orElse(null));
	}

	@Transactional
	public void unfollow(UUID id) {
		require(id);
		followers.findByTicketIdAndUserId(id, current.id()).ifPresent(f -> {
			f.softDelete(current.id());
			followers.save(f);
		});
	}

	public List<TicketFollowerDetailDto> followers(UUID id) {
		require(id);
		return followers.findByTicketId(id).stream()
				.map(f -> mapper.toFollower(f, users.findById(f.getUserId()).orElse(null)))
				.toList();
	}

	@Transactional
	public TicketAttachmentDetailDto attachment(UUID id, CreateTicketAttachmentRequest request) {
		var ticket = require(id);
		var attachment = new TicketAttachment();
		attachment.setOrganizationId(ticket.getOrganizationId());
		attachment.setTicketId(id);
		attachment.setFileName(request.fileName());
		attachment.setContentType(request.contentType());
		attachment.setFileSizeBytes(request.fileSizeBytes());
		attachment.setStoragePath("stub://" + id + "/" + UUID.randomUUID());
		attachment.setUploadedByUserId(current.id());
		attachment.setCreatedBy(current.id());
		attachments.save(attachment);
		return mapper.toAttachment(attachment, users.findById(current.id()).orElse(null));
	}

	public List<TicketAttachmentDetailDto> attachments(UUID id) {
		require(id);
		return attachments.findByTicketId(id).stream()
				.map(a -> mapper.toAttachment(a, users.findById(a.getUploadedByUserId()).orElse(null)))
				.toList();
	}

	public TicketAttachmentDetailDto attachment(UUID id, UUID attachmentId) {
		require(id);
		var item = attachments.findById(attachmentId).orElseThrow();
		if (!item.getTicketId().equals(id)) {
			throw new NoSuchElementException();
		}
		return mapper.toAttachment(item, users.findById(item.getUploadedByUserId()).orElse(null));
	}

	@Transactional
	public void deleteAttachment(UUID id, UUID attachmentId) {
		require(id);
		var item = attachments.findById(attachmentId).orElseThrow();
		if (!item.getTicketId().equals(id)) {
			throw new NoSuchElementException();
		}
		attachments.delete(item);
	}

	public DuplicateTicketDetectionResultDto duplicates(DuplicateTicketCheckRequest request) {
		if (!properties.ai().duplicateTicketDetectionEnabled()) {
			return new DuplicateTicketDetectionResultDto(false, "disabled", List.of(), List.of());
		}
		Set<String> words = words(request.subject() + " " + request.description());
		var similarTickets = tickets.findAll().stream()
				.filter(t -> request.assignedDepartmentId() == null
						|| request.assignedDepartmentId().equals(t.getAssignedDepartmentId()))
				.map(t -> Map.entry(t, overlap(words, t.getSubject() + " " + t.getDescription())))
				.filter(e -> e.getValue() > 0)
				.sorted(java.util.Map.Entry.<Ticket, Long>comparingByValue().reversed())
				.limit(5)
				.map(e -> {
					Ticket t = e.getKey();
					Department dept = departments.findById(t.getAssignedDepartmentId()).orElse(null);
					Category cat = t.getCategoryId() == null ? null : categories.findById(t.getCategoryId()).orElse(null);
					var link = links.findByTicketId(t.getId()).stream().findFirst().orElse(null);
					Incident incident = link == null ? null : incidents.findById(link.getIncidentId()).orElse(null);
					int percent = (int) Math.min(100, e.getValue() * 20);
					return new SimilarTicketDto(
							t.getId(),
							t.getTicketNumber(),
							t.getSubject(),
							EnumDetailDto.of(t.getStatus()),
							dept == null ? "Unknown" : dept.getName(),
							cat == null ? null : cat.getName(),
							percent,
							level(percent),
							e.getValue() + " matching tokens",
							incident == null ? null : incident.getId(),
							incident == null ? null : incident.getIncidentNumber());
				})
				.toList();
		var similarIncidents = incidents.findAll().stream()
				.map(i -> Map.entry(i, overlap(words, i.getTitle() + " " + i.getDescription())))
				.filter(e -> e.getValue() > 0)
				.sorted(java.util.Map.Entry.<Incident, Long>comparingByValue().reversed())
				.limit(5)
				.map(e -> {
					Incident i = e.getKey();
					Department dept = departments.findById(i.getOwnerDepartmentId()).orElse(null);
					int percent = (int) Math.min(100, e.getValue() * 20);
					return new SimilarIncidentDto(
							i.getId(),
							i.getIncidentNumber(),
							i.getTitle(),
							EnumDetailDto.of(i.getStatus()),
							EnumDetailDto.of(i.getSeverity()),
							dept == null ? "Unknown" : dept.getName(),
							percent,
							level(percent),
							e.getValue() + " matching tokens");
				})
				.toList();
		return new DuplicateTicketDetectionResultDto(true, "keyword", similarTickets, similarIncidents);
	}

	private void record(Ticket ticket, String field, String old, String value) {
		var item = new TicketHistory();
		item.setOrganizationId(ticket.getOrganizationId());
		item.setTicketId(ticket.getId());
		item.setFieldName(field);
		item.setOldValue(old);
		item.setNewValue(value);
		item.setChangedByUserId(current.id());
		item.setCreatedBy(current.id());
		history.save(item);
	}

	private void recordEmail(Ticket ticket, TicketEmailKind kind, User recipient, String summary) {
		if (recipient == null) {
			return;
		}
		var email = new TicketEmailMessage();
		email.setOrganizationId(ticket.getOrganizationId());
		email.setTicketId(ticket.getId());
		email.setKind(kind);
		email.setSubject(ticket.getTicketNumber() + " " + kind.name());
		email.setRecipientEmail(recipient.getEmail());
		email.setRecipientDisplayName(recipient.getDisplayName());
		email.setSummary(summary);
		email.setSucceeded(true);
		email.setTriggeredByUserId(current.id());
		email.setCreatedBy(current.id());
		emails.save(email);
	}

	private Ticket require(UUID id) {
		return tickets.findById(id).orElseThrow(() -> new NoSuchElementException("Ticket not found."));
	}

	private TicketDetailDto detail(Ticket ticket) {
		Department department = departments.findById(ticket.getAssignedDepartmentId()).orElse(null);
		User requester = users.findById(ticket.getRequesterId()).orElse(null);
		User assigned = ticket.getAssignedToUserId() == null ? null : users.findById(ticket.getAssignedToUserId()).orElse(null);
		Category category = ticket.getCategoryId() == null ? null : categories.findById(ticket.getCategoryId()).orElse(null);
		SubCategory sub = ticket.getSubCategoryId() == null ? null : subCategories.findById(ticket.getSubCategoryId()).orElse(null);
		var commentDtos = comments.findByTicketId(ticket.getId()).stream()
				.map(c -> mapper.toComment(c, users.findById(c.getAuthorUserId()).orElse(null), activeRoles(c.getAuthorUserId())))
				.toList();
		var historyDtos = history.findByTicketId(ticket.getId()).stream()
				.map(h -> mapper.toHistory(h, users.findById(h.getChangedByUserId()).orElse(null)))
				.toList();
		var attachmentDtos = attachments.findByTicketId(ticket.getId()).stream()
				.map(a -> mapper.toAttachment(a, users.findById(a.getUploadedByUserId()).orElse(null)))
				.toList();
		var followerList = followers.findByTicketId(ticket.getId());
		boolean followed = followerList.stream().anyMatch(f -> f.getUserId().equals(current.id()));
		Incident linked = links.findByTicketId(ticket.getId()).stream()
				.findFirst()
				.flatMap(l -> incidents.findById(l.getIncidentId()))
				.orElse(null);
		return mapper.toDetail(
				ticket,
				department,
				requester,
				assigned,
				category,
				sub,
				commentDtos,
				historyDtos,
				attachmentDtos,
				followerList.size(),
				followed,
				linked);
	}

	private PagedResultDto<TicketSummaryDetailDto> list(Predicate<Ticket> filter, int skip, int take) {
		var items = tickets.findAll().stream()
				.filter(filter)
				.sorted(Comparator.comparing(Ticket::getCreatedAt).reversed())
				.map(this::summaryOf)
				.toList();
		return PagedResultDto.slice(items, skip, take);
	}

	private TicketSummaryDetailDto summaryOf(Ticket ticket) {
		return mapper.toSummary(
				ticket,
				departments.findById(ticket.getAssignedDepartmentId()).orElse(null),
				users.findById(ticket.getRequesterId()).orElse(null),
				ticket.getAssignedToUserId() == null ? null : users.findById(ticket.getAssignedToUserId()).orElse(null),
				ticket.getCategoryId() == null ? null : categories.findById(ticket.getCategoryId()).orElse(null),
				ticket.getSubCategoryId() == null ? null : subCategories.findById(ticket.getSubCategoryId()).orElse(null));
	}

	private Set<UserRole> activeRoles(UUID userId) {
		return roles.findByUserId(userId).stream()
				.filter(r -> r.isCurrentlyActive())
				.map(r -> r.getRole())
				.collect(Collectors.toSet());
	}

	private static Set<String> words(String text) {
		return new HashSet<>(Arrays.asList(text.toLowerCase(Locale.ROOT).split("\\W+")));
	}

	private static long overlap(Set<String> words, String text) {
		return Arrays.stream(text.toLowerCase(Locale.ROOT).split("\\W+")).filter(words::contains).count();
	}

	private static String level(int percent) {
		if (percent >= 75) {
			return "high";
		}
		if (percent >= 50) {
			return "medium";
		}
		return "low";
	}
}
