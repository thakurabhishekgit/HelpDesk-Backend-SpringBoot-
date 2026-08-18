package com.newmark.ehts.realtime;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.net.URI;
import java.util.UUID;

/**
 * Minimal ASP.NET Core SignalR JSON hub protocol handler for {@code /hubs/ehts}.
 * Supports JoinTicket / LeaveTicket / JoinIncident / LeaveIncident (same as .NET EhtsHub).
 */
@Component
public class SignalRHubHandler extends TextWebSocketHandler {
	private static final Logger log = LoggerFactory.getLogger(SignalRHubHandler.class);

	private final SignalRConnectionRegistry registry;
	private final ObjectMapper objectMapper = new ObjectMapper();

	public SignalRHubHandler(SignalRConnectionRegistry registry) {
		this.registry = registry;
	}

	@Override
	public void afterConnectionEstablished(WebSocketSession session) throws Exception {
		String token = queryParam(session, "id");
		if (token == null || token.isBlank()) {
			session.close(CloseStatus.NOT_ACCEPTABLE.withReason("Missing connection id"));
			return;
		}
		var pending = registry.takePending(token);
		if (pending == null) {
			session.close(CloseStatus.NOT_ACCEPTABLE.withReason("Unknown connection"));
			return;
		}
		session.getAttributes().put(SignalRConnectionRegistry.ATTR_CONNECTION_TOKEN, pending.connectionToken());
		session.getAttributes().put(SignalRConnectionRegistry.ATTR_USER_ID, pending.userId());
		session.getAttributes().put(SignalRConnectionRegistry.ATTR_HANDSHAKE_DONE, Boolean.FALSE);
		registry.bindSession(pending.connectionToken(), session);
		log.debug("SignalR WebSocket attached user={} token={}", pending.userId(), pending.connectionToken());
	}

	@Override
	protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
		Boolean handshakeDone = (Boolean) session.getAttributes().get(SignalRConnectionRegistry.ATTR_HANDSHAKE_DONE);
		for (String frame : SignalRProtocol.splitFrames(message.getPayload())) {
			JsonNode node = objectMapper.readTree(frame);
			if (!Boolean.TRUE.equals(handshakeDone)) {
				handleHandshake(session, node);
				handshakeDone = Boolean.TRUE;
				continue;
			}
			handleHubMessage(session, node);
		}
	}

	private void handleHandshake(WebSocketSession session, JsonNode node) throws IOException {
		if (!SignalRProtocol.isHandshake(node)) {
			session.sendMessage(new TextMessage(safeHandshakeError("Expected handshake message")));
			session.close(CloseStatus.PROTOCOL_ERROR);
			return;
		}
		String protocol = node.path("protocol").asText();
		if (!"json".equalsIgnoreCase(protocol)) {
			session.sendMessage(new TextMessage(safeHandshakeError("Only json protocol is supported")));
			session.close(CloseStatus.NOT_ACCEPTABLE);
			return;
		}
		session.getAttributes().put(SignalRConnectionRegistry.ATTR_HANDSHAKE_DONE, Boolean.TRUE);
		session.sendMessage(new TextMessage(SignalRProtocol.handshakeOk()));

		UUID userId = (UUID) session.getAttributes().get(SignalRConnectionRegistry.ATTR_USER_ID);
		String connectionToken = (String) session.getAttributes().get(SignalRConnectionRegistry.ATTR_CONNECTION_TOKEN);
		if (userId != null && connectionToken != null) {
			registry.joinGroup(connectionToken, EhtsHubGroups.user(userId));
		}
	}

	private void handleHubMessage(WebSocketSession session, JsonNode node) throws Exception {
		int type = node.path("type").asInt(-1);
		if (type == SignalRProtocol.TYPE_PING) {
			session.sendMessage(new TextMessage(SignalRProtocol.ping(objectMapper)));
			return;
		}
		if (type == SignalRProtocol.TYPE_CLOSE) {
			session.close(CloseStatus.NORMAL);
			return;
		}
		if (type != SignalRProtocol.TYPE_INVOCATION) {
			return;
		}

		String target = node.path("target").asText();
		String invocationId = node.hasNonNull("invocationId") ? node.get("invocationId").asText() : null;
		JsonNode args = node.path("arguments");
		String connectionToken = (String) session.getAttributes().get(SignalRConnectionRegistry.ATTR_CONNECTION_TOKEN);

		try {
			switch (target) {
				case "JoinTicket" -> registry.joinGroup(connectionToken, EhtsHubGroups.ticket(argUuid(args, 0)));
				case "LeaveTicket" -> registry.leaveGroup(connectionToken, EhtsHubGroups.ticket(argUuid(args, 0)));
				case "JoinIncident" -> registry.joinGroup(connectionToken, EhtsHubGroups.incident(argUuid(args, 0)));
				case "LeaveIncident" -> registry.leaveGroup(connectionToken, EhtsHubGroups.incident(argUuid(args, 0)));
				default -> {
					if (invocationId != null) {
						session.sendMessage(new TextMessage(
								SignalRProtocol.completionError(objectMapper, invocationId, "Unknown hub method: " + target)));
					}
					return;
				}
			}
			if (invocationId != null) {
				session.sendMessage(new TextMessage(SignalRProtocol.completion(objectMapper, invocationId)));
			}
		} catch (IllegalArgumentException ex) {
			if (invocationId != null) {
				session.sendMessage(new TextMessage(
						SignalRProtocol.completionError(objectMapper, invocationId, ex.getMessage())));
			}
		}
	}

	private static UUID argUuid(JsonNode args, int index) {
		if (args == null || !args.isArray() || args.size() <= index) {
			throw new IllegalArgumentException("Missing argument");
		}
		return UUID.fromString(args.get(index).asText());
	}

	@Override
	public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
		String token = (String) session.getAttributes().get(SignalRConnectionRegistry.ATTR_CONNECTION_TOKEN);
		registry.removeSession(token);
	}

	private static String queryParam(WebSocketSession session, String name) {
		URI uri = session.getUri();
		if (uri == null || uri.getQuery() == null) {
			return null;
		}
		for (String part : uri.getQuery().split("&")) {
			int eq = part.indexOf('=');
			if (eq > 0 && name.equals(part.substring(0, eq))) {
				return java.net.URLDecoder.decode(part.substring(eq + 1), java.nio.charset.StandardCharsets.UTF_8);
			}
		}
		return null;
	}

	private String safeHandshakeError(String message) {
		try {
			return SignalRProtocol.handshakeError(message);
		} catch (Exception e) {
			return SignalRProtocol.withRecordSeparator("{\"error\":\"" + message + "\"}");
		}
	}
}
