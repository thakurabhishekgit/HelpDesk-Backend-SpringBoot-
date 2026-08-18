package com.newmark.ehts.web;

import com.newmark.ehts.domain.enums.AppEnums;
import com.newmark.ehts.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
@RequestMapping("/api/users")
public class UsersController {
	private final UserService service;

	public UsersController(UserService service) {
		this.service = service;
	}

	@GetMapping("/me")
	public Map<String, Object> me() {
		return service.me();
	}

	@GetMapping("/me/photo")
	public ResponseEntity<byte[]> photo() {
		byte[] data = service.photo();
		if (data == null) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(data);
	}

	@GetMapping("/agents")
	@PreAuthorize("hasAnyRole('SystemAdmin','ApplicationSupport','ITAgent','FacilitiesAgent','HRAgent','TransportAgent','DepartmentManager')")
	public List<Map<String, Object>> agents(@RequestParam(required = false) UUID departmentId) {
		return service.agents(departmentId);
	}

	@GetMapping("/me/department-access")
	public List<Map<String, Object>> myAccess() {
		return service.myAccess();
	}

	@GetMapping
	@PreAuthorize("hasRole('SystemAdmin')")
	public Object list(
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take,
			@RequestParam(required = false) Boolean isActive) {
		return service.list(skip, take, isActive);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasRole('SystemAdmin')")
	public Map<String, Object> create(@Valid @RequestBody CreateUserRequest request) {
		return service.create(
				request.email(),
				request.password(),
				request.displayName(),
				request.requesterRoleTier(),
				request.roles(),
				request.departmentAccess());
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasRole('SystemAdmin')")
	public Map<String, Object> get(@PathVariable UUID id) {
		return service.get(id);
	}

	@PatchMapping("/{id}/requester-tier")
	@PreAuthorize("hasRole('SystemAdmin')")
	public Map<String, Object> tier(@PathVariable UUID id, @RequestBody UpdateTierRequest request) {
		return service.tier(id, request.requesterRoleTier());
	}

	@PatchMapping("/{id}/roles")
	@PreAuthorize("hasRole('SystemAdmin')")
	public Map<String, Object> roles(@PathVariable UUID id, @RequestBody AssignRolesRequest request) {
		return service.roles(id, request.roles());
	}

	@GetMapping("/{id}/department-access")
	@PreAuthorize("hasRole('SystemAdmin')")
	public List<Map<String, Object>> access(@PathVariable UUID id) {
		return service.access(id);
	}

	@PutMapping("/{id}/department-access")
	@PreAuthorize("hasRole('SystemAdmin')")
	public List<Map<String, Object>> access(@PathVariable UUID id, @RequestBody SetAccessRequest request) {
		return service.setAccess(id, request.departmentAccess());
	}

	public record CreateUserRequest(
			@Email String email,
			@Size(min = 8) String password,
			@NotBlank String displayName,
			@NotNull AppEnums.RequesterRoleTier requesterRoleTier,
			@NotEmpty List<AppEnums.UserRole> roles,
			List<UserService.DepartmentAccessInput> departmentAccess) {}

	public record UpdateTierRequest(AppEnums.RequesterRoleTier requesterRoleTier) {}

	public record AssignRolesRequest(List<AppEnums.UserRole> roles) {}

	public record SetAccessRequest(List<UserService.DepartmentAccessInput> departmentAccess) {}
}
