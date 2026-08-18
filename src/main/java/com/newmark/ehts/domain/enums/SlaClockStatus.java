package com.newmark.ehts.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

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
	@Override
	public int getValue() {
		return value;
	}

	@JsonCreator
	public static SlaClockStatus create(Object v) {
		return IntEnums.fromNameOrValue(SlaClockStatus.class, v);
	}
}
