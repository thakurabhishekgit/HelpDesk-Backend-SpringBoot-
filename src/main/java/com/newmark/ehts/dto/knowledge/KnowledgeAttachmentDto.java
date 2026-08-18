package com.newmark.ehts.dto.knowledge;

import java.time.Instant;
import java.util.UUID;

public record KnowledgeAttachmentDto(
		UUID id, String fileName, String contentType, long fileSizeBytes, String downloadUrl, Instant createdAt) {}
