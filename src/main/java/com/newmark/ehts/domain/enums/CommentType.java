package com.newmark.ehts.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum CommentType implements IntEnum {
	PublicReply(1),
	InternalNote(2),
	System(3),
	EmailInbound(4),
	EmailOutbound(5);

	private final int value;

	CommentType(int value) {
		this.value = value;
	}

	@JsonValue
	@Override
	public int getValue() {
		return value;
	}

	@JsonCreator
	public static CommentType create(Object v) {
		return IntEnums.fromNameOrValue(CommentType.class, v);
	}
}
