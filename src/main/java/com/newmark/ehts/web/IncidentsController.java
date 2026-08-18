package com.newmark.ehts.web;

import com.newmark.ehts.domain.enums.AppEnums;
import com.newmark.ehts.service.IncidentService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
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

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/incidents")
public class IncidentsController {
	private final IncidentService service;

	public IncidentsController(IncidentService service) {
		this.service = service;
	}

	@GetMapping
	public Object list(
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take,
			@RequestParam(required = false) AppEnums.IncidentStatus status,
			@RequestParam(required = false) AppEnums.IncidentSeverity severity,
			@RequestParam(defaultValue = "false") Boolean activeOnly) {
		return service.list(skip, take, status, severity, activeOnly);
	}

	@GetMapping("/me/summary")
	public Map<String, Object> summary() {
		return service.mySummary();
	}

	@GetMapping("/me/subscribed")
	public Object subscribed(
			@RequestParam(defaultValue = "0") int skip, @RequestParam(defaultValue = "50") int take) {
		return service.subscribed(skip, take);
	}

	@GetMapping("/{id}")
	public Map<String, Object> get(@PathVariable UUID id) {
		return service.get(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Map<String, Object> create(@RequestBody CreateIncidentRequest request) {
		AppEnums.TicketVisibility visibility =
				request.visibility() == null ? AppEnums.TicketVisibility.Public : request.visibility();
		return service.create(
				request.title(),
				request.description(),
				request.severity(),
				request.ownerDepartmentId(),
				request.assignedToUserId(),
				visibility);
	}

	@PutMapping("/{id}")
	public Map<String, Object> update(@PathVariable UUID id, @RequestBody UpdateIncidentRequest request) {
		return service.update(
				id,
				request.title(),
				request.description(),
				request.severity(),
				request.ownerDepartmentId(),
				request.assignedToUserId(),
				request.visibility());
	}

	@PatchMapping("/{id}/status")
	public Map<String, Object> status(@PathVariable UUID id, @RequestBody StatusRequest request) {
		return service.status(id, request.status());
	}

	@PostMapping("/{id}/subscribe")
	public Map<String, Object> subscribe(
			@PathVariable UUID id, @RequestBody(required = false) SubscribeRequest request) {
		return service.subscribe(id, request == null ? null : request.sourceTicketId());
	}

	@DeleteMapping("/{id}/subscribe/me")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void unsubscribe(@PathVariable UUID id) {
		service.unsubscribe(id);
	}

	@GetMapping("/{id}/updates")
	public Object updates(
			@PathVariable UUID id,
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take) {
		return service.updates(id, skip, take);
	}

	@PostMapping("/{id}/updates")
	@ResponseStatus(HttpStatus.CREATED)
	public Map<String, Object> addUpdate(@PathVariable UUID id, @RequestBody UpdateMessageRequest request) {
		return service.addUpdate(id, request.message(), request.isPublic(), request.statusChange());
	}

	@GetMapping("/{id}/subscribers")
	public Object subscribers(
			@PathVariable UUID id,
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take) {
		return service.subscribers(id, skip, take);
	}

	@GetMapping("/{id}/tickets")
	public Object tickets(
			@PathVariable UUID id,
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take) {
		return service.linked(id, skip, take);
	}

	@PostMapping("/{id}/tickets/{ticketId}/link")
	@ResponseStatus(HttpStatus.CREATED)
	public Map<String, Object> link(
			@PathVariable UUID id,
			@PathVariable UUID ticketId,
			@RequestBody(required = false) LinkRequest request) {
		return service.link(id, ticketId, request == null ? null : request.linkReason());
	}

	@DeleteMapping("/{id}/tickets/{ticketId}/link")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void unlink(@PathVariable UUID id, @PathVariable UUID ticketId) {
		service.unlink(id, ticketId);
	}

	public record CreateIncidentRequest(
			@NotBlank String title,
			@NotBlank String description,
			@NotNull AppEnums.IncidentSeverity severity,
			@NotNull UUID ownerDepartmentId,
			UUID assignedToUserId,
			AppEnums.TicketVisibility visibility) {}

	public record UpdateIncidentRequest(
			String title,
			String description,
			AppEnums.IncidentSeverity severity,
			UUID ownerDepartmentId,
			UUID assignedToUserId,
			AppEnums.TicketVisibility visibility) {}

	public record StatusRequest(AppEnums.IncidentStatus status) {}

	public record SubscribeRequest(UUID sourceTicketId) {}

	public record UpdateMessageRequest(
			String message, boolean isPublic, AppEnums.IncidentStatus statusChange) {}

	public record LinkRequest(String linkReason) {}
}
