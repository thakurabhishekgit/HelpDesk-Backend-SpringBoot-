package com.newmark.ehts.dto.ticket;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record TransferTicketDepartmentRequest(
		@NotNull UUID assignedDepartmentId, UUID categoryId, UUID subCategoryId) {}
