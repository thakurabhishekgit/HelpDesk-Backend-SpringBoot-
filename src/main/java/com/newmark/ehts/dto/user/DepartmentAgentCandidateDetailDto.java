package com.newmark.ehts.dto.user;

import java.util.List;
import java.util.UUID;

public record DepartmentAgentCandidateDetailDto(
		UUID id,
		String email,
		String displayName,
		List<String> activeRoles,
		boolean hasDepartmentAccess,
		boolean hasProfilePhoto) {}
