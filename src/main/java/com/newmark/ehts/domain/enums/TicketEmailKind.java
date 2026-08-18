package com.newmark.ehts.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum TicketEmailKind implements IntEnum {
	Assigned(1),
	StatusChanged(2),
	ResolvedOrClosed(3),
	Created(4),
	AssignedToAgent(5);

	private final int value;

	TicketEmailKind(int value) {
		this.value = value;
	}

	@JsonValue
	@Override
	public int getValue() {
		return value;
	}

	@JsonCreator
	public static TicketEmailKind create(Object v) {
		return IntEnums.fromNameOrValue(TicketEmailKind.class, v);
	}
}
