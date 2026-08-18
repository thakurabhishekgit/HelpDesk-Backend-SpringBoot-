package com.newmark.ehts.dto.ticket;

import com.newmark.ehts.domain.enums.TicketPriority;
import com.newmark.ehts.domain.enums.TicketVisibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record UpdateTicketRequest(
		@NotBlank String subject,
		@NotBlank String description,
		@NotNull TicketPriority priority,
		@NotNull TicketVisibility visibility,
		UUID categoryId,
		UUID subCategoryId) {}
