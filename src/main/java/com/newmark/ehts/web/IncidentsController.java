package com.newmark.ehts.web;

import com.newmark.ehts.domain.enums.IncidentSeverity;
import com.newmark.ehts.domain.enums.IncidentStatus;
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
import com.newmark.ehts.service.IncidentService;
import jakarta.validation.Valid;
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

import java.util.UUID;

@RestController
@RequestMapping("/api/incidents")
public class IncidentsController {
	private final IncidentService service;

	public IncidentsController(IncidentService service) {
		this.service = service;
	}

	@GetMapping
	public PagedResultDto<IncidentSummaryDetailDto> list(
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take,
			@RequestParam(required = false) IncidentStatus status,
			@RequestParam(required = false) IncidentSeverity severity,
			@RequestParam(defaultValue = "false") Boolean activeOnly) {
		return service.list(skip, take, status, severity, activeOnly);
	}

	@GetMapping("/me/summary")
	public MyIncidentsSummaryDetailDto summary() {
		return service.mySummary();
	}

	@GetMapping("/me/subscribed")
	public PagedResultDto<IncidentSummaryDetailDto> subscribed(
			@RequestParam(defaultValue = "0") int skip, @RequestParam(defaultValue = "50") int take) {
		return service.subscribed(skip, take);
	}

	@GetMapping("/{id}")
	public IncidentDetailDto get(@PathVariable UUID id) {
		return service.get(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public IncidentDetailDto create(@Valid @RequestBody CreateIncidentRequest request) {
		return service.create(request);
	}

	@PutMapping("/{id}")
	public IncidentDetailDto update(@PathVariable UUID id, @Valid @RequestBody UpdateIncidentRequest request) {
		return service.update(id, request);
	}

	@PatchMapping("/{id}/status")
	public IncidentDetailDto status(@PathVariable UUID id, @Valid @RequestBody UpdateIncidentStatusRequest request) {
		return service.status(id, request);
	}

	@PostMapping("/{id}/subscribe")
	public IncidentSubscriberDetailDto subscribe(
			@PathVariable UUID id, @RequestBody(required = false) SubscribeIncidentRequest request) {
		return service.subscribe(id, request);
	}

	@DeleteMapping("/{id}/subscribe/me")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void unsubscribe(@PathVariable UUID id) {
		service.unsubscribe(id);
	}

	@GetMapping("/{id}/updates")
	public PagedResultDto<IncidentUpdateDetailDto> updates(
			@PathVariable UUID id,
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take) {
		return service.updates(id, skip, take);
	}

	@PostMapping("/{id}/updates")
	@ResponseStatus(HttpStatus.CREATED)
	public IncidentUpdateDetailDto addUpdate(
			@PathVariable UUID id, @Valid @RequestBody CreateIncidentUpdateRequest request) {
		return service.addUpdate(id, request);
	}

	@GetMapping("/{id}/subscribers")
	public PagedResultDto<IncidentSubscriberDetailDto> subscribers(
			@PathVariable UUID id,
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take) {
		return service.subscribers(id, skip, take);
	}

	@GetMapping("/{id}/tickets")
	public PagedResultDto<LinkedTicketSummaryDto> tickets(
			@PathVariable UUID id,
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take) {
		return service.linked(id, skip, take);
	}

	@PostMapping("/{id}/tickets/{ticketId}/link")
	@ResponseStatus(HttpStatus.CREATED)
	public LinkedTicketSummaryDto link(
			@PathVariable UUID id,
			@PathVariable UUID ticketId,
			@RequestBody(required = false) LinkTicketToIncidentRequest request) {
		return service.link(id, ticketId, request);
	}

	@DeleteMapping("/{id}/tickets/{ticketId}/link")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void unlink(@PathVariable UUID id, @PathVariable UUID ticketId) {
		service.unlink(id, ticketId);
	}
}
