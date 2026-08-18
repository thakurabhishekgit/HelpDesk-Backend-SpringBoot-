package com.newmark.ehts.dto.auth;

import java.util.List;

public record EntraProfileDetailDto(
		String objectId,
		String displayName,
		String mail,
		String userPrincipalName,
		String jobTitle,
		String department,
		String officeLocation,
		String mobilePhone,
		List<String> businessPhones,
		String employeeId) {}
