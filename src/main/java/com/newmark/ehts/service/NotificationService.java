package com.newmark.ehts.service;

import com.newmark.ehts.domain.entity.InAppNotification;
import com.newmark.ehts.domain.entity.Ticket;
import com.newmark.ehts.dto.common.PagedResultDto;
import com.newmark.ehts.dto.notification.InAppNotificationDetailDto;
import com.newmark.ehts.dto.notification.NotificationTicketContextDto;
import com.newmark.ehts.dto.notification.UnreadNotificationCountDto;
import com.newmark.ehts.repository.InAppNotificationRepository;
import com.newmark.ehts.repository.TicketRepository;
import com.newmark.ehts.repository.UserRepository;
import com.newmark.ehts.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class NotificationService {
	private final InAppNotificationRepository notifications;
	private final TicketRepository tickets;
	private final UserRepository users;
	private final CurrentUser current;

	public NotificationService(
			InAppNotificationRepository notifications,
			TicketRepository tickets,
			UserRepository users,
			CurrentUser current) {
		this.notifications = notifications;
		this.tickets = tickets;
		this.users = users;
		this.current = current;
	}

	public PagedResultDto<InAppNotificationDetailDto> mine(int skip, int take, Boolean unreadOnly) {
		var items = notifications.findByUserId(current.id()).stream()
				.filter(n -> !Boolean.TRUE.equals(unreadOnly) || !n.isRead())
				.map(this::toDto)
				.toList();
		return PagedResultDto.slice(items, skip, take);
	}

	public UnreadNotificationCountDto unread() {
		long count = notifications.findByUserId(current.id()).stream().filter(n -> !n.isRead()).count();
		return new UnreadNotificationCountDto((int) count);
	}

	@Transactional
	public void read(UUID id) {
		var notification = notifications.findById(id)
				.filter(item -> item.getUserId().equals(current.id()))
				.orElseThrow();
		notification.setRead(true);
		notification.setReadAt(Instant.now());
		notification.touch(current.id());
		notifications.save(notification);
	}

	@Transactional
	public void readAll() {
		notifications.findByUserId(current.id()).stream()
				.filter(n -> !n.isRead())
				.forEach(n -> {
					n.setRead(true);
					n.setReadAt(Instant.now());
					n.touch(current.id());
					notifications.save(n);
				});
	}

	private InAppNotificationDetailDto toDto(InAppNotification notification) {
		NotificationTicketContextDto ticketCtx = null;
		if ("ticket".equalsIgnoreCase(notification.getEntityType()) && notification.getEntityId() != null) {
			Ticket ticket = tickets.findById(notification.getEntityId()).orElse(null);
			if (ticket != null) {
				String assignee = ticket.getAssignedToUserId() == null
						? null
						: users.findById(ticket.getAssignedToUserId()).map(u -> u.getDisplayName()).orElse(null);
				ticketCtx = new NotificationTicketContextDto(
						ticket.getTicketNumber(), ticket.getSubject(), ticket.getStatus().name(), assignee);
			}
		}
		return new InAppNotificationDetailDto(
				notification.getId(),
				notification.getTitle(),
				notification.getBody(),
				notification.getEntityType(),
				notification.getEntityId(),
				notification.isRead(),
				notification.getReadAt(),
				notification.getCreatedAt(),
				ticketCtx);
	}
}
