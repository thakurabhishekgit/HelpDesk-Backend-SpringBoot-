package com.newmark.ehts.web;

import com.newmark.ehts.dto.common.PagedResultDto;
import com.newmark.ehts.dto.notification.InAppNotificationDetailDto;
import com.newmark.ehts.dto.notification.UnreadNotificationCountDto;
import com.newmark.ehts.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationsController {
	private final NotificationService service;

	public NotificationsController(NotificationService service) {
		this.service = service;
	}

	@GetMapping("/me")
	public PagedResultDto<InAppNotificationDetailDto> mine(
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take,
			@RequestParam(required = false) Boolean unreadOnly) {
		return service.mine(skip, take, unreadOnly);
	}

	@GetMapping("/me/unread-count")
	public UnreadNotificationCountDto unread() {
		return service.unread();
	}

	@PatchMapping("/{id}/read")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void read(@PathVariable UUID id) {
		service.read(id);
	}

	@PatchMapping("/me/read-all")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void readAll() {
		service.readAll();
	}
}
