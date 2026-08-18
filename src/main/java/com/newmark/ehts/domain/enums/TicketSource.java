package com.newmark.ehts.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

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
	@Override
	public int getValue() {
		return value;
	}

	@JsonCreator
	public static TicketSource create(Object v) {
		return IntEnums.fromNameOrValue(TicketSource.class, v);
	}
}
