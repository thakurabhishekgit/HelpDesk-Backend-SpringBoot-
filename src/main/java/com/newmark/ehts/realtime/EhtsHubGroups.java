package com.newmark.ehts.realtime;

import java.util.UUID;

/** Mirrors .NET {@code EhtsHub} group helpers. */
public final class EhtsHubGroups {
	private EhtsHubGroups() {}

	public static String user(UUID userId) {
		return "user:" + userId;
	}

	public static String ticket(UUID ticketId) {
		return "ticket:" + ticketId;
	}

	public static String incident(UUID incidentId) {
		return "incident:" + incidentId;
	}
}
