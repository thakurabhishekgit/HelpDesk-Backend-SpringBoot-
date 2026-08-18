package com.newmark.ehts.web;

import com.newmark.ehts.domain.enums.RequesterRoleTier;
import com.newmark.ehts.dto.common.PagedResultDto;
import com.newmark.ehts.dto.user.AgentUserDetailDto;
import com.newmark.ehts.dto.user.AssignRolesRequest;
import com.newmark.ehts.dto.user.CreateUserRequest;
import com.newmark.ehts.dto.user.SetUserDepartmentAccessRequest;
import com.newmark.ehts.dto.user.UpdateRequesterRoleTierRequest;
import com.newmark.ehts.dto.user.UserDepartmentAccessDetailDto;
import com.newmark.ehts.dto.user.UserDetailDto;
import com.newmark.ehts.dto.user.UserProfileDetailDto;
import com.newmark.ehts.dto.user.UserSummaryDetailDto;
import com.newmark.ehts.security.AuthRoles;
import com.newmark.ehts.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UsersController {
	private final UserService service;

	public UsersController(UserService service) {
		this.service = service;
	}

	@GetMapping("/me")
	public UserProfileDetailDto me() {
		return service.me();
	}

	@GetMapping("/me/photo")
	public ResponseEntity<byte[]> myPhoto() {
		return service.myPhoto();
	}

	@GetMapping("/agents")
	@PreAuthorize(AuthRoles.AGENT)
	public List<AgentUserDetailDto> agents(@RequestParam(required = false) UUID departmentId) {
		return service.agents(departmentId);
	}

	@GetMapping("/me/department-access")
	public List<UserDepartmentAccessDetailDto> myAccess() {
		return service.myAccess();
	}

	@GetMapping
	@PreAuthorize(AuthRoles.ADMIN)
	public PagedResultDto<UserSummaryDetailDto> list(
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take,
			@RequestParam(required = false) Boolean isActive,
			@RequestParam(required = false) String search,
			@RequestParam(required = false) RequesterRoleTier requesterRoleTier,
			@RequestParam(required = false) String joinedWithin,
			@RequestParam(required = false) Instant joinedFrom,
			@RequestParam(required = false) Instant joinedTo,
			@RequestParam(required = false) String sortBy) {
		return service.list(skip, take, isActive, search, requesterRoleTier, joinedWithin, joinedFrom, joinedTo, sortBy);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize(AuthRoles.ADMIN)
	public UserDetailDto create(@Valid @RequestBody CreateUserRequest request) {
		return service.create(request);
	}

	@GetMapping("/{id}/photo")
	public ResponseEntity<byte[]> photo(@PathVariable UUID id) {
		return service.photo(id);
	}

	@GetMapping("/{id}/directory")
	public UserProfileDetailDto directory(@PathVariable UUID id) {
		return service.directory(id);
	}

	@GetMapping("/{id}")
	@PreAuthorize(AuthRoles.ADMIN)
	public UserDetailDto get(@PathVariable UUID id) {
		return service.get(id);
	}

	@PatchMapping("/{id}/requester-tier")
	@PreAuthorize(AuthRoles.ADMIN)
	public UserDetailDto tier(@PathVariable UUID id, @Valid @RequestBody UpdateRequesterRoleTierRequest request) {
		return service.tier(id, request);
	}

	@PatchMapping("/{id}/roles")
	@PreAuthorize(AuthRoles.ADMIN)
	public UserDetailDto roles(@PathVariable UUID id, @Valid @RequestBody AssignRolesRequest request) {
		return service.roles(id, request);
	}

	@GetMapping("/{id}/department-access")
	@PreAuthorize(AuthRoles.ADMIN)
	public List<UserDepartmentAccessDetailDto> access(@PathVariable UUID id) {
		return service.access(id);
	}

	@PutMapping("/{id}/department-access")
	@PreAuthorize(AuthRoles.ADMIN)
	public List<UserDepartmentAccessDetailDto> access(
			@PathVariable UUID id, @Valid @RequestBody SetUserDepartmentAccessRequest request) {
		return service.setAccess(id, request);
	}
}
