package com.newmark.ehts.dto.notification;

import java.time.Instant;
import java.util.UUID;

public record InAppNotificationDetailDto(
		UUID id,
		String title,
		String body,
		String entityType,
		UUID entityId,
		boolean isRead,
		Instant readAt,
		Instant createdAt,
		NotificationTicketContextDto ticket) {}
