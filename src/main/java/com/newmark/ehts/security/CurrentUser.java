package com.newmark.ehts.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CurrentUser {
	public UUID id() {
		return id(SecurityContextHolder.getContext().getAuthentication());
	}

	public UUID id(Authentication authentication) {
		if (authentication == null || !authentication.isAuthenticated()) {
			throw new AccessDeniedException("Authentication is required.");
		}
		try {
			return UUID.fromString(authentication.getName());
		} catch (RuntimeException ex) {
			throw new AccessDeniedException("Invalid authenticated user.", ex);
		}
	}
}
