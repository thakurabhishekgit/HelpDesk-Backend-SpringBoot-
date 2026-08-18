package com.newmark.ehts.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import com.newmark.ehts.domain.enums.RequesterRoleTier;

public record DevRegisterRequest(
		@Email @NotBlank String email,
		@Size(min = 8) String password,
		@NotBlank String displayName,
		RequesterRoleTier requesterRoleTier) {}
