package com.newmark.ehts.dto.user;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record SetUserDepartmentAccessRequest(@NotNull @Valid List<DepartmentAccessItemRequest> departments) {}
