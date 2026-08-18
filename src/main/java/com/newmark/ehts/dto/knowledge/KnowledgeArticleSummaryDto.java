package com.newmark.ehts.dto.knowledge;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record KnowledgeArticleSummaryDto(
		UUID id,
		String title,
		String summary,
		UUID departmentId,
		String departmentName,
		List<String> tags,
		boolean isPublished,
		Instant publishedAt,
		Instant lastUpdatedAt,
		int attachmentCount) {}
