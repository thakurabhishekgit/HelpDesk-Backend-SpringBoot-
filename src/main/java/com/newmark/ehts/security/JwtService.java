package com.newmark.ehts.security;

import com.newmark.ehts.domain.entity.Entities;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {
	public static final String ROLE_CLAIM = "http://schemas.microsoft.com/ws/2008/06/identity/claims/role";
	public static final String NAME_CLAIM = "http://schemas.xmlsoap.org/ws/2005/05/identity/claims/name";
	private final JwtProperties properties;
	private final SecretKey key;

	public JwtService(JwtProperties properties) {
		this.properties = properties;
		this.key = Keys.hmacShaKeyFor(properties.signingKey().getBytes(StandardCharsets.UTF_8));
	}

	public Token create(Entities.User user, List<String> roles) {
		Instant now = Instant.now();
		Instant expires = now.plus(properties.expiryHours(), ChronoUnit.HOURS);
		String jwt = Jwts.builder().issuer(properties.issuer()).audience().add(properties.audience()).and()
				.subject(user.getId().toString()).issuedAt(Date.from(now)).expiration(Date.from(expires))
				.claim("email", user.getEmail()).claim(NAME_CLAIM, user.getDisplayName())
				.claim(ROLE_CLAIM, roles).claim("org_id", user.getOrganizationId().toString())
				.claim("role_tier", user.getRequesterRoleTier().name()).signWith(key).compact();
		return new Token(jwt, expires);
	}

	public Claims parse(String token) {
		return Jwts.parser().verifyWith(key).requireIssuer(properties.issuer())
				.requireAudience(properties.audience()).build().parseSignedClaims(token).getPayload();
	}

	public record Token(String value, Instant expiresAt) {}
}
