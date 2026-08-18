package com.newmark.ehts.dto.user;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record DepartmentAccessItemRequest(@NotNull UUID departmentId, boolean isPrimaryQueue) {}
