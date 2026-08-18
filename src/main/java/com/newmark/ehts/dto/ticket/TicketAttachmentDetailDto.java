package com.newmark.ehts.dto.ticket;

import com.newmark.ehts.dto.common.AuditMetadataDto;

import java.time.Instant;
import java.util.UUID;

public record TicketAttachmentDetailDto(
		UUID id,
		String fileName,
		String contentType,
		long fileSizeBytes,
		String storageProvider,
		String storagePath,
		String downloadUrl,
		UserReferenceDto uploadedBy,
		AuditMetadataDto audit,
		Instant createdAt) {}
