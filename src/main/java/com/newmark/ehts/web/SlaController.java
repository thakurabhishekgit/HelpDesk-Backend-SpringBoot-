package com.newmark.ehts.web;

import com.newmark.ehts.service.SlaService;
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
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/sla")
public class SlaController {
	private final SlaService service;

	public SlaController(SlaService service) {
		this.service = service;
	}

	@GetMapping("/policies")
	@PreAuthorize("hasRole('SystemAdmin')")
	public Object policies(
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take,
			@RequestParam(defaultValue = "true") Boolean isActive) {
		return service.policies(skip, take, isActive);
	}

	@GetMapping("/policies/{id}")
	@PreAuthorize("hasRole('SystemAdmin')")
	public Map<String, Object> policy(@PathVariable UUID id) {
		return service.policy(id);
	}

	@PostMapping("/policies")
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasRole('SystemAdmin')")
	public Map<String, Object> create(@RequestBody PolicyRequest request) {
		return service.create(
				request.name(),
				request.description(),
				request.isDefault(),
				request.isActive(),
				request.warningThresholdPercent(),
				request.tiers());
	}

	@PutMapping("/policies/{id}")
	@PreAuthorize("hasRole('SystemAdmin')")
	public Map<String, Object> update(@PathVariable UUID id, @RequestBody PolicyRequest request) {
		return service.update(
				id,
				request.name(),
				request.description(),
				request.isDefault(),
				request.isActive(),
				request.warningThresholdPercent());
	}

	@PutMapping("/policies/{id}/tiers")
	@PreAuthorize("hasRole('SystemAdmin')")
	public Map<String, Object> tiers(@PathVariable UUID id, @RequestBody TiersRequest request) {
		return service.setTiers(id, request.tiers());
	}

	@GetMapping("/tickets/{ticketId}")
	public Map<String, Object> ticket(@PathVariable UUID ticketId) {
		return service.ticket(ticketId);
	}

	@GetMapping("/tickets/{ticketId}/events")
	public List<Map<String, Object>> events(@PathVariable UUID ticketId) {
		return service.events(ticketId);
	}

	public record PolicyRequest(
			String name,
			String description,
			boolean isDefault,
			boolean isActive,
			int warningThresholdPercent,
			List<SlaService.TierInput> tiers) {}

	public record TiersRequest(List<SlaService.TierInput> tiers) {}
}
