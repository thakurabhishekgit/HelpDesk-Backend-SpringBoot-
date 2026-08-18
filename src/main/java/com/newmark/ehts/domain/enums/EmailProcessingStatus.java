package com.newmark.ehts.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum EmailProcessingStatus implements IntEnum {
	Pending(1),
	Processed(2),
	Failed(3),
	Skipped(4);

	private final int value;

	EmailProcessingStatus(int value) {
		this.value = value;
	}

	@JsonValue
	@Override
	public int getValue() {
		return value;
	}

	@JsonCreator
	public static EmailProcessingStatus create(Object v) {
		return IntEnums.fromNameOrValue(EmailProcessingStatus.class, v);
	}
}
