package com.newmark.ehts.dto.notification;

public record NotificationTicketContextDto(
		String ticketNumber, String subject, String status, String assigneeDisplayName) {}
