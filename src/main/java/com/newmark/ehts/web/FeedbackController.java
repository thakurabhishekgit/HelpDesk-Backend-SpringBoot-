package com.newmark.ehts.web;

import com.newmark.ehts.domain.enums.AppEnums;
import com.newmark.ehts.service.FeedbackService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {
	private final FeedbackService service;

	public FeedbackController(FeedbackService service) {
		this.service = service;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Map<String, Object> create(@RequestBody FeedbackRequest request) {
		return service.create(request.category(), request.message(), request.rating());
	}

	@GetMapping("/me")
	public Object mine(
			@RequestParam(defaultValue = "0") int skip, @RequestParam(defaultValue = "50") int take) {
		return service.mine(skip, take);
	}

	@GetMapping
	@PreAuthorize("hasRole('SystemAdmin')")
	public Object all(
			@RequestParam(defaultValue = "0") int skip, @RequestParam(defaultValue = "50") int take) {
		return service.all(skip, take);
	}

	public record FeedbackRequest(AppEnums.FeedbackCategory category, String message, Integer rating) {}
}
