package com.newmark.ehts.realtime;

import com.newmark.ehts.config.AppProperties;
import com.newmark.ehts.security.JwtService;
import io.jsonwebtoken.Claims;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

@Configuration
@EnableWebSocket
public class SignalRWebSocketConfig implements WebSocketConfigurer {

	private final SignalRHubHandler hubHandler;
	private final AppProperties appProperties;
	private final JwtService jwtService;
	private final SignalRConnectionRegistry registry;

	public SignalRWebSocketConfig(
			SignalRHubHandler hubHandler,
			AppProperties appProperties,
			JwtService jwtService,
			SignalRConnectionRegistry registry) {
		this.hubHandler = hubHandler;
		this.appProperties = appProperties;
		this.jwtService = jwtService;
		this.registry = registry;
	}

	@Override
	public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
		String[] origins = appProperties.cors().originList().toArray(String[]::new);
		registry.addHandler(hubHandler, "/hubs/ehts")
				.addInterceptors(new AuthHandshakeInterceptor(jwtService, this.registry))
				.setAllowedOrigins(origins.length == 0 ? new String[]{"*"} : origins);
	}

	/**
	 * Validates JWT ({@code access_token} or Bearer) and pending negotiate token before upgrade.
	 */
	static final class AuthHandshakeInterceptor implements HandshakeInterceptor {
		private final JwtService jwtService;
		private final SignalRConnectionRegistry connectionRegistry;

		AuthHandshakeInterceptor(JwtService jwtService, SignalRConnectionRegistry connectionRegistry) {
			this.jwtService = jwtService;
			this.connectionRegistry = connectionRegistry;
		}

		@Override
		public boolean beforeHandshake(
				ServerHttpRequest request,
				ServerHttpResponse response,
				WebSocketHandler wsHandler,
				Map<String, Object> attributes) {
			String accessToken = null;
			String connectionToken = null;
			if (request instanceof ServletServerHttpRequest servletRequest) {
				var http = servletRequest.getServletRequest();
				accessToken = http.getParameter("access_token");
				connectionToken = http.getParameter("id");
				if (accessToken == null || accessToken.isBlank()) {
					String header = http.getHeader("Authorization");
					if (header != null && header.startsWith("Bearer ")) {
						accessToken = header.substring(7).trim();
					}
				}
			}
			if (accessToken == null || accessToken.isBlank() || connectionToken == null || connectionToken.isBlank()) {
				return false;
			}
			try {
				Claims claims = jwtService.parse(accessToken);
				var pending = connectionRegistry.peekPending(connectionToken);
				if (pending == null || !pending.userId().toString().equals(claims.getSubject())) {
					return false;
				}
				attributes.put(SignalRConnectionRegistry.ATTR_CONNECTION_TOKEN, pending.connectionToken());
				attributes.put(SignalRConnectionRegistry.ATTR_USER_ID, pending.userId());
				return true;
			} catch (RuntimeException ex) {
				return false;
			}
		}

		@Override
		public void afterHandshake(
				ServerHttpRequest request,
				ServerHttpResponse response,
				WebSocketHandler wsHandler,
				Exception exception) {
			// no-op
		}
	}
}
