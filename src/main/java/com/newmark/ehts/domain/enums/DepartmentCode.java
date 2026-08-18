package com.newmark.ehts.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum DepartmentCode implements IntEnum {
	ITSupport(1),
	Facilities(2),
	HR(3),
	Transport(4),
	Administration(5),
	PlatformSupport(6),
	General(7),
	Finance(8);

	private final int value;

	DepartmentCode(int value) {
		this.value = value;
	}

	@JsonValue
	@Override
	public int getValue() {
		return value;
	}

	@JsonCreator
	public static DepartmentCode create(Object v) {
		return IntEnums.fromNameOrValue(DepartmentCode.class, v);
	}
}
