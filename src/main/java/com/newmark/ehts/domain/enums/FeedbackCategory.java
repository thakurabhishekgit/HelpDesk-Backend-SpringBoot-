package com.newmark.ehts.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum FeedbackCategory implements IntEnum {
	General(1),
	Bug(2),
	FeatureRequest(3),
	Usability(4);

	private final int value;

	FeedbackCategory(int value) {
		this.value = value;
	}

	@JsonValue
	@Override
	public int getValue() {
		return value;
	}

	@JsonCreator
	public static FeedbackCategory create(Object v) {
		return IntEnums.fromNameOrValue(FeedbackCategory.class, v);
	}
}
