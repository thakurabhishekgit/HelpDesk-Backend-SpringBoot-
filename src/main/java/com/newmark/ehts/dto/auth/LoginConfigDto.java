package com.newmark.ehts.dto.auth;

public record LoginConfigDto(String environment, boolean devLoginEnabled, boolean adminLoginEnabled) {}
