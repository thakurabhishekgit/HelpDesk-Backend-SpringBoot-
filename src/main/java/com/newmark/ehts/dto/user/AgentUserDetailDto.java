package com.newmark.ehts.dto.user;

import java.util.UUID;

public record AgentUserDetailDto(
		UUID id, String email, String displayName, boolean isPrimaryQueue, boolean hasProfilePhoto) {}
