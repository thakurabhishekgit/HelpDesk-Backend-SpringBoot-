package com.newmark.ehts.dto.department;

import java.util.List;

public record CreateDepartmentCategoryRequest(String name, String description, List<String> subCategories) {}
