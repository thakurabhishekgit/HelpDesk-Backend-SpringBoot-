package com.newmark.ehts.realtime;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Component
public class SignalRConnectionRegistry {

	public static final String ATTR_CONNECTION_TOKEN = "signalr.connectionToken";
	public static final String ATTR_USER_ID = "signalr.userId";
	public static final String ATTR_HANDSHAKE_DONE = "signalr.handshakeDone";

	private final Map<String, PendingConnection> pending = new ConcurrentHashMap<>();
	private final Map<String, WebSocketSession> sessionsByToken = new ConcurrentHashMap<>();
	private final Map<String, Set<String>> groupMembers = new ConcurrentHashMap<>();

	/**
	 * @param useSeparateToken when true (negotiate v1), client connects with {@code connectionToken};
	 *                         when false (v0), client connects with {@code connectionId}.
	 */
	public PendingConnection createPending(UUID userId, boolean useSeparateToken) {
		String connectionId = UUID.randomUUID().toString();
		String connectionToken = useSeparateToken ? UUID.randomUUID().toString() : connectionId;
		PendingConnection pendingConnection = new PendingConnection(connectionId, connectionToken, userId, Instant.now());
		pending.put(connectionToken, pendingConnection);
		return pendingConnection;
	}

	public PendingConnection peekPending(String connectionToken) {
		return pending.get(connectionToken);
	}

	public PendingConnection takePending(String connectionToken) {
		return pending.remove(connectionToken);
	}

	public void bindSession(String connectionToken, WebSocketSession session) {
		sessionsByToken.put(connectionToken, session);
	}

	public void removeSession(String connectionToken) {
		if (connectionToken == null) {
			return;
		}
		sessionsByToken.remove(connectionToken);
		pending.remove(connectionToken);
		groupMembers.values().forEach(members -> members.remove(connectionToken));
	}

	public void joinGroup(String connectionToken, String group) {
		groupMembers.computeIfAbsent(group, g -> new CopyOnWriteArraySet<>()).add(connectionToken);
	}

	public void leaveGroup(String connectionToken, String group) {
		Set<String> members = groupMembers.get(group);
		if (members != null) {
			members.remove(connectionToken);
		}
	}

	public Set<WebSocketSession> sessionsInGroup(String group) {
		Set<String> tokens = groupMembers.getOrDefault(group, Set.of());
		Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();
		for (String token : tokens) {
			WebSocketSession session = sessionsByToken.get(token);
			if (session != null && session.isOpen()) {
				sessions.add(session);
			}
		}
		return sessions;
	}

	public record PendingConnection(String connectionId, String connectionToken, UUID userId, Instant createdAt) {}
}
