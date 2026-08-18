package com.newmark.ehts.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum SlaMetricType implements IntEnum {
	FirstResponse(1),
	Resolution(2);

	private final int value;

	SlaMetricType(int value) {
		this.value = value;
	}

	@JsonValue
	@Override
	public int getValue() {
		return value;
	}

	@JsonCreator
	public static SlaMetricType create(Object v) {
		return IntEnums.fromNameOrValue(SlaMetricType.class, v);
	}
}
