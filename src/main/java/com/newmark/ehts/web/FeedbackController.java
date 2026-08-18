package com.newmark.ehts.web;

import com.newmark.ehts.dto.common.PagedResultDto;
import com.newmark.ehts.dto.feedback.CreatePlatformFeedbackRequest;
import com.newmark.ehts.dto.feedback.PlatformFeedbackDetailDto;
import com.newmark.ehts.security.AuthRoles;
import com.newmark.ehts.service.FeedbackService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {
	private final FeedbackService service;

	public FeedbackController(FeedbackService service) {
		this.service = service;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public PlatformFeedbackDetailDto create(@Valid @RequestBody CreatePlatformFeedbackRequest request) {
		return service.create(request);
	}

	@GetMapping("/me")
	public PagedResultDto<PlatformFeedbackDetailDto> mine(
			@RequestParam(defaultValue = "0") int skip, @RequestParam(defaultValue = "50") int take) {
		return service.mine(skip, take);
	}

	@GetMapping
	@PreAuthorize(AuthRoles.ADMIN)
	public PagedResultDto<PlatformFeedbackDetailDto> all(
			@RequestParam(defaultValue = "0") int skip, @RequestParam(defaultValue = "50") int take) {
		return service.all(skip, take);
	}
}
