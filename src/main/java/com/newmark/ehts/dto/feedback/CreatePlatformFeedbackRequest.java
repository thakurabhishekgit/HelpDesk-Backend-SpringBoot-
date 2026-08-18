package com.newmark.ehts.dto.feedback;

import com.newmark.ehts.domain.enums.FeedbackCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreatePlatformFeedbackRequest(@NotNull FeedbackCategory category, @NotBlank String message, Integer rating) {}
