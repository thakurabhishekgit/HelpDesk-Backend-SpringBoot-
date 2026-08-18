package com.newmark.ehts.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum NotificationChannel implements IntEnum {
	InApp(1),
	Email(2),
	Teams(3);

	private final int value;

	NotificationChannel(int value) {
		this.value = value;
	}

	@JsonValue
	@Override
	public int getValue() {
		return value;
	}

	@JsonCreator
	public static NotificationChannel create(Object v) {
		return IntEnums.fromNameOrValue(NotificationChannel.class, v);
	}
}
