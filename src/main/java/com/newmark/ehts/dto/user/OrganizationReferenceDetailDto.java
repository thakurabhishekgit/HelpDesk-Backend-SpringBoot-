package com.newmark.ehts.dto.user;

import java.util.UUID;

public record OrganizationReferenceDetailDto(UUID id, String code, String name, boolean isActive) {}
