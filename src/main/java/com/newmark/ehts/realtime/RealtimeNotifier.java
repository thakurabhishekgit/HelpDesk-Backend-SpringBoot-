package com.newmark.ehts.realtime;

import java.util.UUID;

/**
 * Same contract as .NET {@code IRealtimeNotifier} — push SignalR hub events to groups.
 */
public interface RealtimeNotifier {
	void notifyUser(UUID userId, String eventName, Object payload);

	void notifyTicket(UUID ticketId, String eventName, Object payload);

	void notifyIncident(UUID incidentId, String eventName, Object payload);
}
