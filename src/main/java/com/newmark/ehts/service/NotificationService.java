package com.newmark.ehts.service;

import com.newmark.ehts.dto.common.DtoModels;
import com.newmark.ehts.repository.InAppNotificationRepository;
import com.newmark.ehts.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
public class NotificationService {
	private final InAppNotificationRepository notifications;
	private final CurrentUser current;

	public NotificationService(InAppNotificationRepository notifications, CurrentUser current) {
		this.notifications = notifications;
		this.current = current;
	}

	public DtoModels.PagedResultDto<Map<String, Object>> mine(int skip, int take, Boolean unreadOnly) {
		return DtoModels.PagedResultDto.slice(
				notifications.findAll().stream()
						.filter(n -> n.getUserId().equals(current.id()))
						.filter(n -> !Boolean.TRUE.equals(unreadOnly) || !n.isRead())
						.map(EntityViews::of)
						.toList(),
				skip,
				take);
	}

	public Map<String, Object> unread() {
		long count = notifications.findAll().stream()
				.filter(n -> n.getUserId().equals(current.id()) && !n.isRead())
				.count();
		return Map.of("count", count);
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
		notifications.findAll().stream()
				.filter(n -> n.getUserId().equals(current.id()) && !n.isRead())
				.forEach(n -> {
					n.setRead(true);
					n.setReadAt(Instant.now());
					n.touch(current.id());
					notifications.save(n);
				});
	}
}
