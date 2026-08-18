package com.newmark.ehts.dto.ai;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record DuplicateTicketCheckRequest(@NotBlank String subject, @NotBlank String description, UUID assignedDepartmentId) {}
