package com.newmark.ehts.dto.common;

import com.newmark.ehts.domain.enums.IntEnum;

public record EnumDetailDto(int value, String name) {
	public static EnumDetailDto of(IntEnum value) {
		return value == null ? null : new EnumDetailDto(value.getValue(), value.name());
	}
}
