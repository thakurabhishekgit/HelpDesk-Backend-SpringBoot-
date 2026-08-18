package com.newmark.ehts.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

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
	@Override
	public int getValue() {
		return value;
	}

	@JsonCreator
	public static TicketPriority create(Object v) {
		return IntEnums.fromNameOrValue(TicketPriority.class, v);
	}
}
