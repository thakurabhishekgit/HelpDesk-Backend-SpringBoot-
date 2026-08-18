package com.newmark.ehts.dto.ticket;

import com.newmark.ehts.domain.enums.CommentType;
import jakarta.validation.constraints.NotBlank;

public record AddTicketCommentRequest(@NotBlank String body, CommentType commentType) {}
