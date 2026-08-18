package com.newmark.ehts.security;

public final class AuthRoles {
	private AuthRoles() {}

	public static final String ADMIN = "hasRole('SystemAdmin')";

	public static final String AGENT = "hasAnyRole('SystemAdmin','ApplicationSupport','ITAgent',"
			+ "'FacilitiesAgent','HRAgent','TransportAgent','DepartmentManager','Director',"
			+ "'AdministrationAgent','FinanceAgent')";
}
