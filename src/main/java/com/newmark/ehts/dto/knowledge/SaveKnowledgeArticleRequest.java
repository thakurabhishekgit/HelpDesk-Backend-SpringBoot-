package com.newmark.ehts.dto.knowledge;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record SaveKnowledgeArticleRequest(
		@NotNull UUID departmentId,
		@NotBlank String title,
		@NotBlank String summary,
		@NotBlank String bodyMarkdown,
		List<String> tags,
		boolean isPublished) {}
