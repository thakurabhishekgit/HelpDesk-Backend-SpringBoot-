package com.newmark.ehts.web;

import com.newmark.ehts.service.OrganizationService;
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

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/organizations")
@PreAuthorize("hasRole('SystemAdmin')")
public class OrganizationsController {
	private final OrganizationService service;

	public OrganizationsController(OrganizationService service) {
		this.service = service;
	}

	@GetMapping
	public Object list(
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take,
			@RequestParam(required = false) Boolean isActive) {
		return service.list(skip, take, isActive);
	}

	@GetMapping("/{id}")
	public Map<String, Object> get(@PathVariable UUID id) {
		return service.get(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Map<String, Object> create(@RequestBody OrganizationRequest request) {
		return service.create(request.code(), request.name(), request.isActive());
	}

	@PutMapping("/{id}")
	public Map<String, Object> update(@PathVariable UUID id, @RequestBody OrganizationRequest request) {
		return service.update(id, request.name(), request.isActive());
	}

	public record OrganizationRequest(String code, String name, boolean isActive) {}
}
