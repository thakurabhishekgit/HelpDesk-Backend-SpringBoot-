package com.newmark.ehts.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

public final class AppEnums {
	private AppEnums() {}

	public interface IntEnum {
		int getValue();

		String name();
	}

	public static <E extends Enum<E> & IntEnum> E fromValue(Class<E> type, Integer value) {
		if (value == null) {
			return null;
		}
		return Arrays.stream(type.getEnumConstants())
				.filter(e -> e.getValue() == value)
				.findFirst()
				.orElseThrow(() -> new IllegalArgumentException("Unknown " + type.getSimpleName() + ": " + value));
	}

	public static <E extends Enum<E> & IntEnum> E fromNameOrValue(Class<E> type, Object raw) {
		if (raw == null) {
			return null;
		}
		if (raw instanceof Number n) {
			return fromValue(type, n.intValue());
		}
		String s = raw.toString();
		try {
			return Enum.valueOf(type, s);
		} catch (IllegalArgumentException ex) {
			return fromValue(type, Integer.parseInt(s));
		}
	}

	public enum UserRole implements IntEnum {
		SystemAdmin(1),
		ApplicationSupport(2),
		ITAgent(3),
		FacilitiesAgent(4),
		HRAgent(5),
		TransportAgent(6),
		DepartmentManager(7),
		Director(8),
		Employee(9);

		private final int value;

		UserRole(int value) {
			this.value = value;
		}

		@JsonValue
		public int getValue() {
			return value;
		}

		@JsonCreator
		public static UserRole create(Object v) {
			return fromNameOrValue(UserRole.class, v);
		}
	}

	public enum RequesterRoleTier implements IntEnum {
		Associate(1),
		Manager(2),
		Director(3),
		ManagingDirector(4),
		Executive(5);

		private final int value;

		RequesterRoleTier(int value) {
			this.value = value;
		}

		@JsonValue
		public int getValue() {
			return value;
		}

		@JsonCreator
		public static RequesterRoleTier create(Object v) {
			return fromNameOrValue(RequesterRoleTier.class, v);
		}
	}

	public enum DepartmentCode implements IntEnum {
		ITSupport(1),
		Facilities(2),
		HR(3),
		Transport(4),
		Administration(5),
		PlatformSupport(6),
		General(7);

		private final int value;

		DepartmentCode(int value) {
			this.value = value;
		}

		@JsonValue
		public int getValue() {
			return value;
		}

		@JsonCreator
		public static DepartmentCode create(Object v) {
			return fromNameOrValue(DepartmentCode.class, v);
		}
	}

	public enum TicketStatus implements IntEnum {
		New(1),
		Open(2),
		InProgress(3),
		PendingCustomer(4),
		PendingThirdParty(5),
		Escalated(6),
		Resolved(7),
		Closed(8),
		Cancelled(9);

		private final int value;

		TicketStatus(int value) {
			this.value = value;
		}

		@JsonValue
		public int getValue() {
			return value;
		}

		@JsonCreator
		public static TicketStatus create(Object v) {
			return fromNameOrValue(TicketStatus.class, v);
		}

		public boolean isActive() {
			return this == New
					|| this == Open
					|| this == InProgress
					|| this == PendingCustomer
					|| this == PendingThirdParty
					|| this == Escalated;
		}

		public boolean isTerminal() {
			return this == Resolved || this == Closed || this == Cancelled;
		}
	}

	public enum TicketPriority implements IntEnum {
		Low(1),
		Medium(2),
		High(3),
		Critical(4);

		private final int value;

		TicketPriority(int value) {
			this.value = value;
		}

		@JsonValue
		public int getValue() {
			return value;
		}

		@JsonCreator
		public static TicketPriority create(Object v) {
			return fromNameOrValue(TicketPriority.class, v);
		}
	}

	public enum TicketVisibility implements IntEnum {
		Private(1),
		Public(2);

		private final int value;

		TicketVisibility(int value) {
			this.value = value;
		}

		@JsonValue
		public int getValue() {
			return value;
		}

		@JsonCreator
		public static TicketVisibility create(Object v) {
			return fromNameOrValue(TicketVisibility.class, v);
		}
	}

	public enum TicketSource implements IntEnum {
		Portal(1),
		Email(2),
		Agent(3),
		API(4),
		IncidentLink(5);

		private final int value;

		TicketSource(int value) {
			this.value = value;
		}

		@JsonValue
		public int getValue() {
			return value;
		}

		@JsonCreator
		public static TicketSource create(Object v) {
			return fromNameOrValue(TicketSource.class, v);
		}
	}

	public enum CommentType implements IntEnum {
		PublicReply(1),
		InternalNote(2),
		System(3),
		EmailInbound(4),
		EmailOutbound(5);

		private final int value;

		CommentType(int value) {
			this.value = value;
		}

		@JsonValue
		public int getValue() {
			return value;
		}

		@JsonCreator
		public static CommentType create(Object v) {
			return fromNameOrValue(CommentType.class, v);
		}
	}

	public enum IncidentStatus implements IntEnum {
		New(1),
		Investigating(2),
		Identified(3),
		Monitoring(4),
		Resolved(5),
		Closed(6);

		private final int value;

		IncidentStatus(int value) {
			this.value = value;
		}

		@JsonValue
		public int getValue() {
			return value;
		}

		@JsonCreator
		public static IncidentStatus create(Object v) {
			return fromNameOrValue(IncidentStatus.class, v);
		}
	}

	public enum IncidentSeverity implements IntEnum {
		Low(1),
		Medium(2),
		High(3),
		Critical(4);

		private final int value;

		IncidentSeverity(int value) {
			this.value = value;
		}

		@JsonValue
		public int getValue() {
			return value;
		}

		@JsonCreator
		public static IncidentSeverity create(Object v) {
			return fromNameOrValue(IncidentSeverity.class, v);
		}
	}

	public enum SlaMetricType implements IntEnum {
		FirstResponse(1),
		Resolution(2);

		private final int value;

		SlaMetricType(int value) {
			this.value = value;
		}

		@JsonValue
		public int getValue() {
			return value;
		}

		@JsonCreator
		public static SlaMetricType create(Object v) {
			return fromNameOrValue(SlaMetricType.class, v);
		}
	}

	public enum SlaClockStatus implements IntEnum {
		Running(1),
		Paused(2),
		Breached(3),
		Met(4),
		Cancelled(5);

		private final int value;

		SlaClockStatus(int value) {
			this.value = value;
		}

		@JsonValue
		public int getValue() {
			return value;
		}

		@JsonCreator
		public static SlaClockStatus create(Object v) {
			return fromNameOrValue(SlaClockStatus.class, v);
		}
	}

	public enum SlaEventType implements IntEnum {
		Started(1),
		Paused(2),
		Resumed(3),
		Warning(4),
		Breached(5),
		Met(6),
		Escalated(7);

		private final int value;

		SlaEventType(int value) {
			this.value = value;
		}

		@JsonValue
		public int getValue() {
			return value;
		}

		@JsonCreator
		public static SlaEventType create(Object v) {
			return fromNameOrValue(SlaEventType.class, v);
		}
	}

	public enum NotificationChannel implements IntEnum {
		InApp(1),
		Email(2),
		Teams(3);

		private final int value;

		NotificationChannel(int value) {
			this.value = value;
		}

		@JsonValue
		public int getValue() {
			return value;
		}

		@JsonCreator
		public static NotificationChannel create(Object v) {
			return fromNameOrValue(NotificationChannel.class, v);
		}
	}

	public enum FeedbackCategory implements IntEnum {
		General(1),
		Bug(2),
		FeatureRequest(3),
		Usability(4);

		private final int value;

		FeedbackCategory(int value) {
			this.value = value;
		}

		@JsonValue
		public int getValue() {
			return value;
		}

		@JsonCreator
		public static FeedbackCategory create(Object v) {
			return fromNameOrValue(FeedbackCategory.class, v);
		}
	}
}
