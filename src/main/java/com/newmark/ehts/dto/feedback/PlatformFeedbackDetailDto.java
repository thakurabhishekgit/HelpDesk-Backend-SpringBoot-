package com.newmark.ehts.dto.feedback;

import com.newmark.ehts.dto.common.EnumDetailDto;
import com.newmark.ehts.dto.ticket.UserReferenceDto;

import java.time.Instant;
import java.util.UUID;

public record PlatformFeedbackDetailDto(
		UUID id,
		EnumDetailDto category,
		Integer rating,
		String message,
		UserReferenceDto submittedBy,
		Instant createdAt) {}
