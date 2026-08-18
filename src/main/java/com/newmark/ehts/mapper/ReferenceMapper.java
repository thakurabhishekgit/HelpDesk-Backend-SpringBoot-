package com.newmark.ehts.mapper;

import com.newmark.ehts.domain.entity.Category;
import com.newmark.ehts.domain.entity.Department;
import com.newmark.ehts.domain.entity.Organization;
import com.newmark.ehts.domain.entity.SubCategory;
import com.newmark.ehts.domain.entity.User;
import com.newmark.ehts.dto.common.EnumDetailDto;
import com.newmark.ehts.dto.ticket.CategoryReferenceDto;
import com.newmark.ehts.dto.ticket.DepartmentReferenceDto;
import com.newmark.ehts.dto.ticket.SubCategoryReferenceDto;
import com.newmark.ehts.dto.ticket.UserReferenceDto;
import com.newmark.ehts.dto.user.OrganizationReferenceDetailDto;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ReferenceMapper {
	public UserReferenceDto user(User user) {
		if (user == null) {
			return null;
		}
		return new UserReferenceDto(user.getId(), user.getEmail(), user.getDisplayName(), user.hasProfilePhoto());
	}

	public UserReferenceDto user(UUID id, User user) {
		if (user != null) {
			return user(user);
		}
		if (id == null) {
			return null;
		}
		return new UserReferenceDto(id, null, "Unknown", false);
	}

	public DepartmentReferenceDto department(Department department) {
		if (department == null) {
			return null;
		}
		return new DepartmentReferenceDto(
				department.getId(), EnumDetailDto.of(department.getCode()), department.getName());
	}

	public DepartmentReferenceDto department(UUID id, Department department) {
		if (department != null) {
			return department(department);
		}
		if (id == null) {
			return null;
		}
		return new DepartmentReferenceDto(id, null, "Unknown");
	}

	public CategoryReferenceDto category(Category category) {
		return category == null ? null : new CategoryReferenceDto(category.getId(), category.getName());
	}

	public SubCategoryReferenceDto subCategory(SubCategory subCategory) {
		return subCategory == null ? null : new SubCategoryReferenceDto(subCategory.getId(), subCategory.getName());
	}

	public OrganizationReferenceDetailDto organization(Organization organization) {
		if (organization == null) {
			return null;
		}
		return new OrganizationReferenceDetailDto(
				organization.getId(), organization.getCode(), organization.getName(), organization.isActive());
	}
}
