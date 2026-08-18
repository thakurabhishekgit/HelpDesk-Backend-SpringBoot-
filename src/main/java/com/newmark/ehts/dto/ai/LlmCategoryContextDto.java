package com.newmark.ehts.dto.ai;

import java.util.List;
import java.util.UUID;

public record LlmCategoryContextDto(UUID id, String name, List<LlmSubCategoryContextDto> subCategories) {}
