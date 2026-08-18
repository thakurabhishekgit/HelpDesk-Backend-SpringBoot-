package com.newmark.ehts.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum RequesterRoleTier implements IntEnum {
	Associate(1),
	Manager(2),
	Director(3),
	ManagingDirector(4),
	Executive(5);

	private final int value;

	RequesterRoleTier(int value) {
		this.value = value;
	}

	@JsonValue
	@Override
	public int getValue() {
		return value;
	}

	@JsonCreator
	public static RequesterRoleTier create(Object v) {
		return IntEnums.fromNameOrValue(RequesterRoleTier.class, v);
	}
}
