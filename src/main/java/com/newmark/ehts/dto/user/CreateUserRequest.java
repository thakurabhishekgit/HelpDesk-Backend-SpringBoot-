package com.newmark.ehts.dto.user;

import com.newmark.ehts.domain.enums.RequesterRoleTier;
import com.newmark.ehts.domain.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateUserRequest(
		@Email @NotBlank String email,
		@Size(min = 8) String password,
		@NotBlank String displayName,
		@NotNull RequesterRoleTier requesterRoleTier,
		@NotEmpty List<UserRole> roles,
		List<DepartmentAccessItemRequest> departmentAccess) {}
