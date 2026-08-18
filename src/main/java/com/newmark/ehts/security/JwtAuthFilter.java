package com.newmark.ehts.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collection;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {
	private final JwtService jwtService;

	public JwtAuthFilter(JwtService jwtService) {
		this.jwtService = jwtService;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		if (SecurityContextHolder.getContext().getAuthentication() == null) {
			String token = resolveToken(request);
			if (token != null) {
				try {
					Claims claims = jwtService.parse(token);
					Object raw = claims.get(JwtService.ROLE_CLAIM);
					Collection<?> values;
					if (raw instanceof Collection<?> collection) {
						values = collection;
					} else if (raw == null) {
						values = List.of();
					} else {
						values = List.of(raw);
					}
					var authorities = values.stream()
							.map(Object::toString)
							.map(role -> new SimpleGrantedAuthority("ROLE_" + role))
							.toList();
					var auth = new UsernamePasswordAuthenticationToken(claims.getSubject(), null, authorities);
					auth.setDetails(claims);
					SecurityContextHolder.getContext().setAuthentication(auth);
				} catch (RuntimeException ignored) {
					SecurityContextHolder.clearContext();
				}
			}
		}
		chain.doFilter(request, response);
	}

	/**
	 * Bearer header, or {@code access_token} query for SignalR hubs (same as .NET Program.cs).
	 */
	private static String resolveToken(HttpServletRequest request) {
		String header = request.getHeader("Authorization");
		if (header != null && header.startsWith("Bearer ") && header.length() > 7) {
			return header.substring(7).trim();
		}
		String path = request.getRequestURI();
		if (path != null && path.startsWith("/hubs")) {
			String queryToken = request.getParameter("access_token");
			if (queryToken != null && !queryToken.isBlank()) {
				return queryToken.trim();
			}
		}
		return null;
	}
}
