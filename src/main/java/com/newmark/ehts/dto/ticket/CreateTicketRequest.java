package com.newmark.ehts.dto.ticket;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTicketRequest(
		@NotBlank @Size(max = 300) String subject, @NotBlank @Size(max = 8000) String description) {}
