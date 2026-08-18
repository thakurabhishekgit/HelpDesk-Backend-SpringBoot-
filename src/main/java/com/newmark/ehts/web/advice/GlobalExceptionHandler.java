package com.newmark.ehts.web.advice;

import com.newmark.ehts.service.MicrosoftGraphService.GraphException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;

@RestControllerAdvice
public class GlobalExceptionHandler {
	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
	@ExceptionHandler(MethodArgumentNotValidException.class)
	ResponseEntity<Map<String, Object>> validation(MethodArgumentNotValidException ex) {
		Map<String, Object> errors = new LinkedHashMap<>();
		ex.getBindingResult().getFieldErrors().forEach(e -> errors.putIfAbsent(e.getField(), e.getDefaultMessage()));
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("title", "Validation failed");
		body.put("status", 400);
		body.put("errors", errors);
		return problem(HttpStatus.BAD_REQUEST, body);
	}

	@ExceptionHandler(AccessDeniedException.class)
	ResponseEntity<Map<String, Object>> forbidden(AccessDeniedException ex) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("title", "Forbidden");
		body.put("detail", message(ex));
		body.put("status", 403);
		return problem(HttpStatus.FORBIDDEN, body);
	}

	@ExceptionHandler(UnauthorizedAccessException.class)
	ResponseEntity<Map<String, Object>> unauthorizedAccess(UnauthorizedAccessException ex) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("title", "Microsoft sign-in failed");
		body.put("detail", message(ex));
		body.put("status", 401);
		return problem(HttpStatus.UNAUTHORIZED, body);
	}

	@ExceptionHandler(GraphException.class)
	ResponseEntity<Map<String, Object>> graph(GraphException ex) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("title", "Microsoft Graph error");
		body.put("detail", message(ex));
		body.put("status", 502);
		return problem(HttpStatus.BAD_GATEWAY, body);
	}

	@ExceptionHandler(BadCredentialsException.class)
	ResponseEntity<Map<String, Object>> unauthorized(BadCredentialsException ex) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("title", "Invalid credentials");
		body.put("detail", message(ex));
		body.put("status", 401);
		return problem(HttpStatus.UNAUTHORIZED, body);
	}

	@ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
	ResponseEntity<Map<String, Object>> badRequest(Exception ex) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("title", message(ex));
		body.put("status", 400);
		return problem(HttpStatus.BAD_REQUEST, body);
	}

	@ExceptionHandler(NoSuchElementException.class)
	ResponseEntity<Map<String, Object>> notFound(NoSuchElementException ex) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("title", "Not Found");
		body.put("detail", message(ex));
		body.put("status", 404);
		return problem(HttpStatus.NOT_FOUND, body);
	}

	@ExceptionHandler(Exception.class)
	ResponseEntity<Map<String, Object>> other(Exception ex) {
		log.error("Unhandled exception", ex);
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("title", "An unexpected error occurred");
		body.put("detail", message(ex));
		body.put("status", 500);
		return problem(HttpStatus.INTERNAL_SERVER_ERROR, body);
	}

	private ResponseEntity<Map<String, Object>> problem(HttpStatus status, Map<String, Object> body) {
		return ResponseEntity.status(status).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(body);
	}
	private String message(Exception ex) {
		return ex.getMessage() == null || ex.getMessage().isBlank() ? ex.getClass().getSimpleName() : ex.getMessage();
	}

	public static class UnauthorizedAccessException extends RuntimeException {
		public UnauthorizedAccessException(String message) {
			super(message);
		}
	}
}
