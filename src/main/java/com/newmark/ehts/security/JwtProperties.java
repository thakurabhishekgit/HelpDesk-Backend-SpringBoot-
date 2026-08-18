package com.newmark.ehts.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ehts.jwt")
public record JwtProperties(String issuer, String audience, String signingKey, long expiryHours) {
	public JwtProperties {
		issuer = issuer == null ? "EHTS" : issuer;
		audience = audience == null ? "EHTS-Api" : audience;
		expiryHours = expiryHours <= 0 ? 8 : expiryHours;
	}
}
