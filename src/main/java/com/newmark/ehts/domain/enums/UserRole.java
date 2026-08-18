package com.newmark.ehts.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum UserRole implements IntEnum {
	SystemAdmin(1),
	ApplicationSupport(2),
	ITAgent(3),
	FacilitiesAgent(4),
	HRAgent(5),
	TransportAgent(6),
	DepartmentManager(7),
	Director(8),
	Employee(9),
	AdministrationAgent(10),
	FinanceAgent(11);

	private final int value;

	UserRole(int value) {
		this.value = value;
	}

	@JsonValue
	@Override
	public int getValue() {
		return value;
	}

	@JsonCreator
	public static UserRole create(Object v) {
		return IntEnums.fromNameOrValue(UserRole.class, v);
	}

	public boolean isAgent() {
		return this != Employee;
	}
}
