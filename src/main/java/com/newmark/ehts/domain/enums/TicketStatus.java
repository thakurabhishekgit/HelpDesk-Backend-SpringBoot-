package com.newmark.ehts.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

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
	@Override
	public int getValue() {
		return value;
	}

	@JsonCreator
	public static TicketStatus create(Object v) {
		return IntEnums.fromNameOrValue(TicketStatus.class, v);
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
