package com.newmark.ehts.web;

import com.newmark.ehts.dto.email.SendTestEmailRequest;
import com.newmark.ehts.dto.email.SendTestEmailResponse;
import com.newmark.ehts.security.AuthRoles;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/email")
@PreAuthorize(AuthRoles.ADMIN)
public class EmailController {
	@PostMapping("/test")
	public SendTestEmailResponse test(@RequestBody(required = false) SendTestEmailRequest request) {
		throw new ResponseStatusException(
				HttpStatus.SERVICE_UNAVAILABLE,
				"Email is not configured. Graph send remains a stub in this API.");
	}
}
