package com.newmark.ehts.web;

import com.newmark.ehts.dto.common.PagedResultDto;
import com.newmark.ehts.dto.sla.CreateSlaPolicyRequest;
import com.newmark.ehts.dto.sla.SetSlaPolicyTiersRequest;
import com.newmark.ehts.dto.sla.SlaEventDetailDto;
import com.newmark.ehts.dto.sla.SlaPolicyDetailDto;
import com.newmark.ehts.dto.sla.SlaPolicySummaryDetailDto;
import com.newmark.ehts.dto.sla.TicketSlaDetailDto;
import com.newmark.ehts.dto.sla.UpdateSlaPolicyRequest;
import com.newmark.ehts.security.AuthRoles;
import com.newmark.ehts.service.SlaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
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
@RequestMapping("/api/sla")
public class SlaController {
	private final SlaService service;

	public SlaController(SlaService service) {
		this.service = service;
	}

	@GetMapping("/policies")
	@PreAuthorize(AuthRoles.ADMIN)
	public PagedResultDto<SlaPolicySummaryDetailDto> policies(
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take,
			@RequestParam(defaultValue = "true") Boolean isActive) {
		return service.policies(skip, take, isActive);
	}

	@GetMapping("/policies/{id}")
	@PreAuthorize(AuthRoles.ADMIN)
	public SlaPolicyDetailDto policy(@PathVariable UUID id) {
		return service.policy(id);
	}

	@PostMapping("/policies")
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize(AuthRoles.ADMIN)
	public SlaPolicyDetailDto create(@Valid @RequestBody CreateSlaPolicyRequest request) {
		return service.create(request);
	}

	@PutMapping("/policies/{id}")
	@PreAuthorize(AuthRoles.ADMIN)
	public SlaPolicyDetailDto update(@PathVariable UUID id, @Valid @RequestBody UpdateSlaPolicyRequest request) {
		return service.update(id, request);
	}

	@PutMapping("/policies/{id}/tiers")
	@PreAuthorize(AuthRoles.ADMIN)
	public SlaPolicyDetailDto tiers(@PathVariable UUID id, @Valid @RequestBody SetSlaPolicyTiersRequest request) {
		return service.setTiers(id, request);
	}

	@GetMapping("/tickets/{ticketId}")
	public TicketSlaDetailDto ticket(@PathVariable UUID ticketId) {
		return service.ticket(ticketId);
	}

	@GetMapping("/tickets/{ticketId}/events")
	public List<SlaEventDetailDto> events(@PathVariable UUID ticketId) {
		return service.events(ticketId);
	}
}
