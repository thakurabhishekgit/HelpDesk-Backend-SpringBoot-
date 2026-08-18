package com.newmark.ehts.dto.ticket;

import jakarta.validation.constraints.NotBlank;

public record CreateTicketAttachmentRequest(@NotBlank String fileName, @NotBlank String contentType, long fileSizeBytes) {}
