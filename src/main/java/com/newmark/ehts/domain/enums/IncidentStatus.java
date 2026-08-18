package com.newmark.ehts.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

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
	@Override
	public int getValue() {
		return value;
	}

	@JsonCreator
	public static IncidentStatus create(Object v) {
		return IntEnums.fromNameOrValue(IncidentStatus.class, v);
	}

	public boolean isActive() {
		return getValue() < 5;
	}
}
