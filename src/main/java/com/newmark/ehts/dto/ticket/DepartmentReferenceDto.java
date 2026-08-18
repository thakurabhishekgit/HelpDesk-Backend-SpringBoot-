package com.newmark.ehts.dto.ticket;

import com.newmark.ehts.dto.common.EnumDetailDto;

import java.util.UUID;

public record DepartmentReferenceDto(UUID id, EnumDetailDto code, String name) {}
