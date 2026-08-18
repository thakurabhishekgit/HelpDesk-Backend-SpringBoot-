package com.newmark.ehts.web;

import com.newmark.ehts.domain.enums.TicketStatus;
import com.newmark.ehts.dto.ai.DuplicateTicketCheckRequest;
import com.newmark.ehts.dto.ai.DuplicateTicketDetectionResultDto;
import com.newmark.ehts.dto.common.PagedResultDto;
import com.newmark.ehts.dto.incident.IncidentDetailDto;
import com.newmark.ehts.dto.ticket.AddTicketCommentRequest;
import com.newmark.ehts.dto.ticket.AssignTicketRequest;
import com.newmark.ehts.dto.ticket.CreateTicketAttachmentRequest;
import com.newmark.ehts.dto.ticket.CreateTicketRequest;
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
import com.newmark.ehts.security.AuthRoles;
import com.newmark.ehts.service.IncidentService;
import com.newmark.ehts.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tickets")
public class TicketsController {
	private final TicketService tickets;
	private final IncidentService incidents;

	public TicketsController(TicketService tickets, IncidentService incidents) {
		this.tickets = tickets;
		this.incidents = incidents;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public TicketDetailDto create(@Valid @RequestBody CreateTicketRequest request) {
		return tickets.create(request);
	}

	@PostMapping("/duplicate-check")
	public DuplicateTicketDetectionResultDto duplicates(@Valid @RequestBody DuplicateTicketCheckRequest request) {
		return tickets.duplicates(request);
	}

	@GetMapping("/me/summary")
	public MyTicketSummaryDetailDto mySummary() {
		return tickets.summary();
	}

	@GetMapping("/me")
	public PagedResultDto<TicketSummaryDetailDto> my(
			@RequestParam(defaultValue = "0") int skip, @RequestParam(defaultValue = "50") int take) {
		return tickets.my(skip, take);
	}

	@GetMapping("/me/following")
	@PreAuthorize(AuthRoles.AGENT)
	public PagedResultDto<TicketSummaryDetailDto> following(
			@RequestParam(defaultValue = "0") int skip, @RequestParam(defaultValue = "50") int take) {
		return tickets.following(skip, take);
	}

	@GetMapping("/queues/summary")
	public QueueSummaryDetailDto queueSummary() {
		return tickets.queueSummary();
	}

	@GetMapping("/queues/unassigned")
	public PagedResultDto<TicketSummaryDetailDto> unassigned(
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take,
			@RequestParam(required = false) UUID departmentId) {
		return tickets.unassigned(skip, take, departmentId);
	}

	@GetMapping("/queues/mine")
	public PagedResultDto<TicketSummaryDetailDto> mine(
			@RequestParam(defaultValue = "0") int skip, @RequestParam(defaultValue = "50") int take) {
		return tickets.mineQueue(skip, take);
	}

	@GetMapping("/queues/department/{departmentId}")
	public PagedResultDto<TicketSummaryDetailDto> department(
			@PathVariable UUID departmentId,
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take) {
		return tickets.departmentQueue(departmentId, skip, take);
	}

	@GetMapping("/queues/open")
	public PagedResultDto<TicketSummaryDetailDto> open(
			@RequestParam(defaultValue = "0") int skip, @RequestParam(defaultValue = "50") int take) {
		return tickets.open(skip, take);
	}

	@GetMapping("/queues/overdue")
	public PagedResultDto<TicketSummaryDetailDto> overdue(
			@RequestParam(defaultValue = "0") int skip, @RequestParam(defaultValue = "50") int take) {
		return tickets.sla(true, skip, take);
	}

	@GetMapping("/queues/sla-breach")
	public PagedResultDto<TicketSummaryDetailDto> breach(
			@RequestParam(defaultValue = "0") int skip, @RequestParam(defaultValue = "50") int take) {
		return tickets.sla(true, skip, take);
	}

	@GetMapping("/queues/resolved")
	public PagedResultDto<TicketSummaryDetailDto> resolved(
			@RequestParam(defaultValue = "0") int skip, @RequestParam(defaultValue = "50") int take) {
		return tickets.resolved(skip, take);
	}

	@GetMapping
	public PagedResultDto<TicketSummaryDetailDto> list(
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take,
			@RequestParam(required = false) UUID departmentId,
			@RequestParam(required = false) TicketStatus status) {
		return tickets.all(skip, take, departmentId, status);
	}

	@GetMapping("/by-requester/{requesterId}")
	@PreAuthorize(AuthRoles.AGENT)
	public PagedResultDto<TicketSummaryDetailDto> byRequester(
			@PathVariable UUID requesterId,
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take) {
		return tickets.byRequester(requesterId, skip, take);
	}

	@GetMapping("/{id}")
	public TicketDetailDto get(@PathVariable UUID id) {
		return tickets.get(id);
	}

	@GetMapping("/{id}/history")
	public PagedResultDto<TicketHistoryDetailDto> history(
			@PathVariable UUID id,
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take) {
		return tickets.history(id, skip, take);
	}

	@GetMapping("/{id}/activity")
	public List<TicketActivityItemDto> activity(@PathVariable UUID id) {
		return tickets.activity(id);
	}

	@GetMapping("/{id}/email-activity")
	public List<TicketEmailActivityItemDto> emailActivity(@PathVariable UUID id) {
		return tickets.emailActivity(id);
	}

	@GetMapping("/{id}/email-activity/{emailId}/outlook-link")
	public OutlookLinkDto outlookLink(@PathVariable UUID id, @PathVariable UUID emailId) {
		return tickets.outlookLink(id, emailId);
	}

	@PutMapping("/{id}")
	public TicketDetailDto update(@PathVariable UUID id, @Valid @RequestBody UpdateTicketRequest request) {
		return tickets.update(id, request);
	}

	@PatchMapping("/{id}/status")
	public TicketDetailDto status(@PathVariable UUID id, @Valid @RequestBody UpdateTicketStatusRequest request) {
		return tickets.status(id, request);
	}

	@PatchMapping("/{id}/assign")
	public TicketDetailDto assign(@PathVariable UUID id, @Valid @RequestBody AssignTicketRequest request) {
		return tickets.assign(id, request);
	}

	@PatchMapping("/{id}/department")
	public TicketDetailDto transfer(@PathVariable UUID id, @Valid @RequestBody TransferTicketDepartmentRequest request) {
		return tickets.transfer(id, request);
	}

	@PatchMapping("/{id}/unassign")
	public TicketDetailDto unassign(@PathVariable UUID id) {
		return tickets.unassign(id);
	}

	@PostMapping("/{id}/comments")
	@ResponseStatus(HttpStatus.CREATED)
	public TicketCommentDetailDto comment(@PathVariable UUID id, @Valid @RequestBody AddTicketCommentRequest request) {
		return tickets.comment(id, request);
	}

	@PostMapping("/{id}/followers")
	@ResponseStatus(HttpStatus.CREATED)
	public TicketFollowerDetailDto follow(@PathVariable UUID id) {
		return tickets.follow(id);
	}

	@DeleteMapping("/{id}/followers/me")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void unfollow(@PathVariable UUID id) {
		tickets.unfollow(id);
	}

	@PostMapping("/{id}/promote-to-incident")
	@ResponseStatus(HttpStatus.CREATED)
	public IncidentDetailDto promote(@PathVariable UUID id) {
		return incidents.promote(id);
	}

	@GetMapping("/{id}/followers")
	public List<TicketFollowerDetailDto> followers(@PathVariable UUID id) {
		return tickets.followers(id);
	}

	@PostMapping("/{id}/attachments")
	@ResponseStatus(HttpStatus.CREATED)
	public TicketAttachmentDetailDto attachment(
			@PathVariable UUID id, @Valid @RequestBody CreateTicketAttachmentRequest request) {
		return tickets.attachment(id, request);
	}

	@GetMapping("/{id}/attachments")
	public List<TicketAttachmentDetailDto> attachments(@PathVariable UUID id) {
		return tickets.attachments(id);
	}

	@GetMapping("/{id}/attachments/{attachmentId}")
	public TicketAttachmentDetailDto attachment(@PathVariable UUID id, @PathVariable UUID attachmentId) {
		return tickets.attachment(id, attachmentId);
	}

	@DeleteMapping("/{id}/attachments/{attachmentId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteAttachment(@PathVariable UUID id, @PathVariable UUID attachmentId) {
		tickets.deleteAttachment(id, attachmentId);
	}
}
