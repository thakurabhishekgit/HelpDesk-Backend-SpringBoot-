package com.newmark.ehts.dto.metadata;

import com.newmark.ehts.dto.common.EnumDetailDto;

import java.util.List;
import java.util.Map;

public record MetadataEnumsDto(Map<String, List<EnumDetailDto>> enums) {}
