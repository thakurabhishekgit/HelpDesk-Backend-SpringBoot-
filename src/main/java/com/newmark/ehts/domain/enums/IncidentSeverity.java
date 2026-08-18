package com.newmark.ehts.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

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
	@Override
	public int getValue() {
		return value;
	}

	@JsonCreator
	public static IncidentSeverity create(Object v) {
		return IntEnums.fromNameOrValue(IncidentSeverity.class, v);
	}
}
