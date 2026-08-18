package com.newmark.ehts.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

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
	@Override
	public int getValue() {
		return value;
	}

	@JsonCreator
	public static SlaEventType create(Object v) {
		return IntEnums.fromNameOrValue(SlaEventType.class, v);
	}
}
