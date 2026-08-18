package com.newmark.ehts.web;

import com.newmark.ehts.dto.common.PagedResultDto;
import com.newmark.ehts.dto.org.CreateOrganizationRequest;
import com.newmark.ehts.dto.org.OrganizationDetailDto;
import com.newmark.ehts.dto.org.OrganizationSummaryDetailDto;
import com.newmark.ehts.dto.org.UpdateOrganizationRequest;
import com.newmark.ehts.security.AuthRoles;
import com.newmark.ehts.service.OrganizationService;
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

import java.util.UUID;

@RestController
@RequestMapping("/api/organizations")
@PreAuthorize(AuthRoles.ADMIN)
public class OrganizationsController {
	private final OrganizationService service;

	public OrganizationsController(OrganizationService service) {
		this.service = service;
	}

	@GetMapping
	public PagedResultDto<OrganizationSummaryDetailDto> list(
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take,
			@RequestParam(required = false) Boolean isActive) {
		return service.list(skip, take, isActive);
	}

	@GetMapping("/{id}")
	public OrganizationDetailDto get(@PathVariable UUID id) {
		return service.get(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public OrganizationDetailDto create(@Valid @RequestBody CreateOrganizationRequest request) {
		return service.create(request);
	}

	@PutMapping("/{id}")
	public OrganizationDetailDto update(@PathVariable UUID id, @Valid @RequestBody UpdateOrganizationRequest request) {
		return service.update(id, request);
	}
}
