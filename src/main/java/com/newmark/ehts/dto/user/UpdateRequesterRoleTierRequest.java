package com.newmark.ehts.dto.user;

import com.newmark.ehts.domain.enums.RequesterRoleTier;
import jakarta.validation.constraints.NotNull;

public record UpdateRequesterRoleTierRequest(@NotNull RequesterRoleTier requesterRoleTier) {}
