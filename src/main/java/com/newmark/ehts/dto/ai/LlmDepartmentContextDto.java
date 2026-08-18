package com.newmark.ehts.dto.ai;

import java.util.List;
import java.util.UUID;

public record LlmDepartmentContextDto(UUID id, String code, String name, List<LlmCategoryContextDto> categories) {}
