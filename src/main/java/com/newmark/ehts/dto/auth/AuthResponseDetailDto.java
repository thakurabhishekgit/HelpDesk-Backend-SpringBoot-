package com.newmark.ehts.dto.auth;

import com.newmark.ehts.dto.user.OrganizationReferenceDetailDto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AuthResponseDetailDto(
		String token,
		Instant expiresAt,
		long expiresInSeconds,
		String tokenType,
		UUID userId,
		String email,
		String displayName,
		List<String> roles,
		OrganizationReferenceDetailDto organization,
		EntraProfileDetailDto entraProfile) {}
