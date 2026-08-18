package com.newmark.ehts.web;

import com.newmark.ehts.domain.enums.AppEnums;
import com.newmark.ehts.service.IncidentService;
import com.newmark.ehts.service.TicketService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
import java.util.Map;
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
	public Map<String, Object> create(@Valid @RequestBody CreateTicketRequest request) {
		return tickets.create(
				request.subject(),
				request.description(),
				request.priority(),
				request.visibility(),
				request.assignedDepartmentId(),
				request.categoryId(),
				request.subCategoryId());
	}

	@PostMapping("/duplicate-check")
	public Map<String, Object> duplicates(@RequestBody DuplicateRequest request) {
		return tickets.duplicates(request.subject(), request.description(), request.assignedDepartmentId());
	}

	@GetMapping("/me/summary")
	public Map<String, Object> mySummary() {
		return tickets.summary();
	}

	@GetMapping("/me")
	public Object my(
			@RequestParam(defaultValue = "0") int skip, @RequestParam(defaultValue = "50") int take) {
		return tickets.my(skip, take);
	}

	@GetMapping("/me/following")
	@PreAuthorize("hasAnyRole('SystemAdmin','ApplicationSupport','ITAgent','FacilitiesAgent','HRAgent','TransportAgent','DepartmentManager')")
	public Object following(
			@RequestParam(defaultValue = "0") int skip, @RequestParam(defaultValue = "50") int take) {
		return tickets.following(skip, take);
	}

	@GetMapping("/queues/summary")
	public Map<String, Object> queueSummary() {
		return tickets.queueSummary();
	}

	@GetMapping("/queues/unassigned")
	public Object unassigned(
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take,
			@RequestParam(required = false) UUID departmentId) {
		return tickets.unassigned(skip, take, departmentId);
	}

	@GetMapping("/queues/mine")
	public Object mine(
			@RequestParam(defaultValue = "0") int skip, @RequestParam(defaultValue = "50") int take) {
		return tickets.mineQueue(skip, take);
	}

	@GetMapping("/queues/department/{departmentId}")
	public Object department(
			@PathVariable UUID departmentId,
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take) {
		return tickets.departmentQueue(departmentId, skip, take);
	}

	@GetMapping("/queues/open")
	public Object open(
			@RequestParam(defaultValue = "0") int skip, @RequestParam(defaultValue = "50") int take) {
		return tickets.open(skip, take);
	}

	@GetMapping("/queues/overdue")
	public Object overdue(
			@RequestParam(defaultValue = "0") int skip, @RequestParam(defaultValue = "50") int take) {
		return tickets.sla(true, skip, take);
	}

	@GetMapping("/queues/sla-breach")
	public Object breach(
			@RequestParam(defaultValue = "0") int skip, @RequestParam(defaultValue = "50") int take) {
		return tickets.sla(true, skip, take);
	}

	@GetMapping("/queues/resolved")
	public Object resolved(
			@RequestParam(defaultValue = "0") int skip, @RequestParam(defaultValue = "50") int take) {
		return tickets.resolved(skip, take);
	}

	@GetMapping
	public Object list(
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take,
			@RequestParam(required = false) UUID departmentId,
			@RequestParam(required = false) AppEnums.TicketStatus status) {
		return tickets.all(skip, take, departmentId, status);
	}

	@GetMapping("/{id}")
	public Map<String, Object> get(@PathVariable UUID id) {
		return tickets.get(id);
	}

	@GetMapping("/{id}/history")
	public Object history(
			@PathVariable UUID id,
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take) {
		return tickets.history(id, skip, take);
	}

	@PutMapping("/{id}")
	public Map<String, Object> update(@PathVariable UUID id, @RequestBody UpdateTicketRequest request) {
		return tickets.update(
				id,
				request.subject(),
				request.description(),
				request.priority(),
				request.visibility(),
				request.categoryId(),
				request.subCategoryId());
	}

	@PatchMapping("/{id}/status")
	public Map<String, Object> status(@PathVariable UUID id, @RequestBody StatusRequest request) {
		return tickets.status(id, request.status(), request.resolutionNotes());
	}

	@PatchMapping("/{id}/assign")
	public Map<String, Object> assign(@PathVariable UUID id, @RequestBody AssignRequest request) {
		return tickets.assign(id, request.assignedToUserId(), request.reason());
	}

	@PatchMapping("/{id}/department")
	public Map<String, Object> transfer(@PathVariable UUID id, @RequestBody TransferRequest request) {
		return tickets.transfer(
				id, request.assignedDepartmentId(), request.categoryId(), request.subCategoryId());
	}

	@PatchMapping("/{id}/unassign")
	public Map<String, Object> unassign(@PathVariable UUID id) {
		return tickets.unassign(id);
	}

	@PostMapping("/{id}/comments")
	@ResponseStatus(HttpStatus.CREATED)
	public Map<String, Object> comment(@PathVariable UUID id, @RequestBody CommentRequest request) {
		AppEnums.CommentType type =
				request.commentType() == null ? AppEnums.CommentType.PublicReply : request.commentType();
		return tickets.comment(id, request.body(), type);
	}

	@PostMapping("/{id}/followers")
	@ResponseStatus(HttpStatus.CREATED)
	public Map<String, Object> follow(@PathVariable UUID id) {
		return tickets.follow(id);
	}

	@DeleteMapping("/{id}/followers/me")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void unfollow(@PathVariable UUID id) {
		tickets.unfollow(id);
	}

	@PostMapping("/{id}/promote-to-incident")
	@ResponseStatus(HttpStatus.CREATED)
	public Map<String, Object> promote(@PathVariable UUID id) {
		return incidents.promote(id);
	}

	@GetMapping("/{id}/followers")
	public List<Map<String, Object>> followers(@PathVariable UUID id) {
		return tickets.followers(id);
	}

	@PostMapping("/{id}/attachments")
	@ResponseStatus(HttpStatus.CREATED)
	public Map<String, Object> attachment(@PathVariable UUID id, @RequestBody AttachmentRequest request) {
		return tickets.attachment(id, request.fileName(), request.contentType(), request.fileSizeBytes());
	}

	@GetMapping("/{id}/attachments")
	public List<Map<String, Object>> attachments(@PathVariable UUID id) {
		return tickets.attachments(id);
	}

	@GetMapping("/{id}/attachments/{attachmentId}")
	public Map<String, Object> attachment(@PathVariable UUID id, @PathVariable UUID attachmentId) {
		return tickets.attachment(id, attachmentId);
	}

	@DeleteMapping("/{id}/attachments/{attachmentId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteAttachment(@PathVariable UUID id, @PathVariable UUID attachmentId) {
		tickets.deleteAttachment(id, attachmentId);
	}

	public record CreateTicketRequest(
			@NotBlank String subject,
			@NotBlank String description,
			@NotNull AppEnums.TicketPriority priority,
			@NotNull AppEnums.TicketVisibility visibility,
			@NotNull UUID assignedDepartmentId,
			UUID categoryId,
			UUID subCategoryId) {}

	public record UpdateTicketRequest(
			String subject,
			String description,
			AppEnums.TicketPriority priority,
			AppEnums.TicketVisibility visibility,
			UUID categoryId,
			UUID subCategoryId) {}

	public record DuplicateRequest(String subject, String description, UUID assignedDepartmentId) {}

	public record StatusRequest(AppEnums.TicketStatus status, String resolutionNotes) {}

	public record AssignRequest(UUID assignedToUserId, String reason) {}

	public record TransferRequest(UUID assignedDepartmentId, UUID categoryId, UUID subCategoryId) {}

	public record CommentRequest(String body, AppEnums.CommentType commentType) {}

	public record AttachmentRequest(String fileName, String contentType, long fileSizeBytes) {}
}
