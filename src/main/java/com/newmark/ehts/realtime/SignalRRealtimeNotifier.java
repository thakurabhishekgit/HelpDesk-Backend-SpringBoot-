package com.newmark.ehts.realtime;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.UUID;

@Service
public class SignalRRealtimeNotifier implements RealtimeNotifier {
	private static final Logger log = LoggerFactory.getLogger(SignalRRealtimeNotifier.class);

	private final SignalRConnectionRegistry registry;
	private final ObjectMapper objectMapper = new ObjectMapper();

	public SignalRRealtimeNotifier(SignalRConnectionRegistry registry) {
		this.registry = registry;
	}

	@Override
	public void notifyUser(UUID userId, String eventName, Object payload) {
		sendToGroup(EhtsHubGroups.user(userId), eventName, payload);
	}

	@Override
	public void notifyTicket(UUID ticketId, String eventName, Object payload) {
		sendToGroup(EhtsHubGroups.ticket(ticketId), eventName, payload);
	}

	@Override
	public void notifyIncident(UUID incidentId, String eventName, Object payload) {
		sendToGroup(EhtsHubGroups.incident(incidentId), eventName, payload);
	}

	private void sendToGroup(String group, String eventName, Object payload) {
		try {
			String frame = SignalRProtocol.clientInvocation(objectMapper, eventName, payload);
			TextMessage message = new TextMessage(frame);
			for (WebSocketSession session : registry.sessionsInGroup(group)) {
				synchronized (session) {
					if (session.isOpen()) {
						session.sendMessage(message);
					}
				}
			}
		} catch (Exception ex) {
			log.warn("Failed to send SignalR event {} to {}: {}", eventName, group, ex.getMessage());
		}
	}
}
