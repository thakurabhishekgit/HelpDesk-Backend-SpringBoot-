package com.newmark.ehts.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum TicketVisibility implements IntEnum {
	Private(1),
	Public(2);

	private final int value;

	TicketVisibility(int value) {
		this.value = value;
	}

	@JsonValue
	@Override
	public int getValue() {
		return value;
	}

	@JsonCreator
	public static TicketVisibility create(Object v) {
		return IntEnums.fromNameOrValue(TicketVisibility.class, v);
	}
}
