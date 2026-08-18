package com.newmark.ehts.domain.enums;

import java.util.Arrays;

public final class IntEnums {
	private IntEnums() {}

	public static <E extends Enum<E> & IntEnum> E fromValue(Class<E> type, Integer value) {
		if (value == null) {
			return null;
		}
		return Arrays.stream(type.getEnumConstants())
				.filter(e -> e.getValue() == value)
				.findFirst()
				.orElseThrow(() -> new IllegalArgumentException("Unknown " + type.getSimpleName() + ": " + value));
	}

	public static <E extends Enum<E> & IntEnum> E fromNameOrValue(Class<E> type, Object raw) {
		if (raw == null) {
			return null;
		}
		if (raw instanceof Number n) {
			return fromValue(type, n.intValue());
		}
		String s = raw.toString();
		try {
			return Enum.valueOf(type, s);
		} catch (IllegalArgumentException ex) {
			return fromValue(type, Integer.parseInt(s));
		}
	}
}
