package com.newmark.ehts.mapper;

import com.newmark.ehts.domain.entity.Category;
import com.newmark.ehts.domain.entity.Department;
import com.newmark.ehts.domain.entity.SubCategory;
import com.newmark.ehts.dto.common.AuditMetadataDto;
import com.newmark.ehts.dto.common.EnumDetailDto;
import com.newmark.ehts.dto.department.CategoryDetailDto;
import com.newmark.ehts.dto.department.CategorySummaryDetailDto;
import com.newmark.ehts.dto.department.DepartmentDetailDto;
import com.newmark.ehts.dto.department.DepartmentSummaryDetailDto;
import com.newmark.ehts.dto.department.SubCategoryDetailDto;
import com.newmark.ehts.dto.department.SubCategorySummaryDetailDto;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DepartmentMapper {
	public DepartmentSummaryDetailDto toSummary(Department department, int categoryCount) {
		return new DepartmentSummaryDetailDto(
				department.getId(),
				EnumDetailDto.of(department.getCode()),
				department.getName(),
				department.getEmailAlias(),
				department.isActive(),
				department.getSortOrder(),
				categoryCount,
				AuditMetadataDto.from(department));
	}

	public DepartmentDetailDto toDetail(Department department, List<CategoryDetailDto> categories) {
		return new DepartmentDetailDto(
				department.getId(),
				EnumDetailDto.of(department.getCode()),
				department.getName(),
				department.getDescription(),
				department.getEmailAlias(),
				department.isActive(),
				department.getSortOrder(),
				categories,
				AuditMetadataDto.from(department));
	}

	public CategorySummaryDetailDto toCategorySummary(Category category, int subCategoryCount) {
		return new CategorySummaryDetailDto(
				category.getId(),
				category.getDepartmentId(),
				category.getName(),
				category.getDescription(),
				category.isActive(),
				subCategoryCount,
				AuditMetadataDto.from(category));
	}

	public CategoryDetailDto toCategoryDetail(Category category, List<SubCategoryDetailDto> subCategories) {
		return new CategoryDetailDto(
				category.getId(),
				category.getDepartmentId(),
				category.getName(),
				category.getDescription(),
				category.isActive(),
				subCategories,
				AuditMetadataDto.from(category));
	}

	public SubCategoryDetailDto toSubCategory(SubCategory subCategory) {
		return new SubCategoryDetailDto(
				subCategory.getId(),
				subCategory.getCategoryId(),
				subCategory.getName(),
				subCategory.isActive(),
				subCategory.getFirstResponseMinutes(),
				subCategory.getResolutionMinutes(),
				AuditMetadataDto.from(subCategory));
	}

	public SubCategorySummaryDetailDto toSubCategorySummary(SubCategory subCategory, Category category) {
		return new SubCategorySummaryDetailDto(
				subCategory.getId(),
				subCategory.getCategoryId(),
				category == null ? null : category.getName(),
				category == null ? null : category.getDepartmentId(),
				subCategory.getName(),
				subCategory.isActive(),
				subCategory.getFirstResponseMinutes(),
				subCategory.getResolutionMinutes(),
				AuditMetadataDto.from(subCategory));
	}
}
