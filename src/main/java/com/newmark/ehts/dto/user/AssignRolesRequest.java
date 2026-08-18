package com.newmark.ehts.dto.user;

import com.newmark.ehts.domain.enums.UserRole;
import jakarta.validation.constraints.NotEmpty;

import java.time.Instant;
import java.util.List;

public record AssignRolesRequest(@NotEmpty List<UserRole> roles, Instant effectiveFrom) {}
