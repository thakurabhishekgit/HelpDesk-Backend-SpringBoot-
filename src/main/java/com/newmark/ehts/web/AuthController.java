package com.newmark.ehts.web;

import com.newmark.ehts.domain.enums.AppEnums;
import com.newmark.ehts.service.AuthService;
import com.newmark.ehts.service.MicrosoftGraphService.GraphException;
import com.newmark.ehts.web.advice.GlobalExceptionHandler.UnauthorizedAccessException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	private static final Logger log = LoggerFactory.getLogger(AuthController.class);

	private final AuthService auth;

	public AuthController(AuthService auth) {
		this.auth = auth;
	}

	@GetMapping("/login-config")
	public Map<String, Object> loginConfig() {
		return auth.loginConfig();
	}

	@PostMapping("/dev-register")
	@ResponseStatus(HttpStatus.CREATED)
	public ResponseEntity<?> devRegister(@Valid @RequestBody DevRegisterRequest request) {
		try {
			return ResponseEntity.status(HttpStatus.CREATED).body(
					auth.register(request.email(), request.password(), request.displayName(), request.requesterRoleTier()));
		} catch (AuthService.NoSuchEndpointException ex) {
			return ResponseEntity.notFound().build();
		}
	}

	@PostMapping("/dev-login")
	public ResponseEntity<?> devLogin(@Valid @RequestBody DevLoginRequest request) {
		try {
			return ResponseEntity.ok(auth.login(request.email(), request.password()));
		} catch (AuthService.NoSuchEndpointException ex) {
			return ResponseEntity.notFound().build();
		}
	}

	@PostMapping("/admin-login")
	public ResponseEntity<?> adminLogin(@Valid @RequestBody DevLoginRequest request) {
		try {
			return ResponseEntity.ok(auth.adminLogin(request.email(), request.password()));
		} catch (AuthService.NoSuchEndpointException ex) {
			return ResponseEntity.notFound().build();
		}
	}

	@PostMapping("/microsoft-login")
	public ResponseEntity<?> microsoftLogin(@Valid @RequestBody MicrosoftLoginRequest request) {
		log.info("Microsoft login request received (access token length: {})",
				request.accessToken() == null ? 0 : request.accessToken().length());
		try {
			Map<String, Object> response = auth.microsoftLogin(request.accessToken());
			log.info("Microsoft login succeeded for {} (UserId: {}, Roles: {})",
					response.get("email"), response.get("userId"), response.get("roles"));
			return ResponseEntity.ok(response);
		} catch (UnauthorizedAccessException ex) {
			log.warn("Microsoft login unauthorized: {}", ex.getMessage());
			return problem(HttpStatus.UNAUTHORIZED, "Microsoft sign-in failed", ex.getMessage());
		} catch (GraphException ex) {
			log.error("Microsoft Graph error during login: {}", ex.getMessage());
			return problem(HttpStatus.BAD_GATEWAY, "Microsoft Graph error", ex.getMessage());
		}
	}

	private static ResponseEntity<Map<String, Object>> problem(HttpStatus status, String title, String detail) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("title", title);
		body.put("detail", detail);
		body.put("status", status.value());
		return ResponseEntity.status(status).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(body);
	}

	public record DevLoginRequest(@Email @NotBlank String email, @NotBlank String password) {}

	public record DevRegisterRequest(
			@Email @NotBlank String email,
			@Size(min = 8) String password,
			@NotBlank String displayName,
			AppEnums.RequesterRoleTier requesterRoleTier) {}

	public record MicrosoftLoginRequest(@NotBlank String accessToken) {}
}
