package com.newmark.ehts.dto.ticket;

import java.util.UUID;

public record UserReferenceDto(UUID id, String email, String displayName, boolean hasProfilePhoto) {}
