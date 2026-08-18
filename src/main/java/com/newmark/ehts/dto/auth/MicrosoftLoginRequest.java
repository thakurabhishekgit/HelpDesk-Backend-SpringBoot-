package com.newmark.ehts.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record MicrosoftLoginRequest(@NotBlank String accessToken) {}
