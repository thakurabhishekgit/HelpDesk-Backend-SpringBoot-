package com.newmark.ehts.service;

import com.newmark.ehts.domain.entity.Entities;
import com.newmark.ehts.domain.enums.AppEnums;
import com.newmark.ehts.dto.common.DtoModels;
import com.newmark.ehts.repository.CategoryRepository;
import com.newmark.ehts.repository.DepartmentRepository;
import com.newmark.ehts.repository.SubCategoryRepository;
import com.newmark.ehts.repository.UserRepository;
import com.newmark.ehts.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
public class DepartmentService {
	private final DepartmentRepository departments;
	private final CategoryRepository categories;
	private final SubCategoryRepository subCategories;
	private final UserRepository users;
	private final CurrentUser current;

	public DepartmentService(
			DepartmentRepository departments,
			CategoryRepository categories,
			SubCategoryRepository subCategories,
			UserRepository users,
			CurrentUser current) {
		this.departments = departments;
		this.categories = categories;
		this.subCategories = subCategories;
		this.users = users;
		this.current = current;
	}

	public DtoModels.PagedResultDto<Map<String, Object>> list(int skip, int take, Boolean active) {
		return DtoModels.PagedResultDto.slice(
				departments.findAll().stream()
						.filter(active(Entities.Department::isActive, active))
						.map(EntityViews::of)
						.toList(),
				skip,
				take);
	}

	public Map<String, Object> get(UUID id) {
		return EntityViews.of(departments.findById(id).orElseThrow());
	}

	public Map<String, Object> category(UUID id) {
		return EntityViews.of(categories.findById(id).orElseThrow());
	}

	public Map<String, Object> subCategory(UUID id) {
		return EntityViews.of(subCategories.findById(id).orElseThrow());
	}

	public DtoModels.PagedResultDto<Map<String, Object>> categories(UUID dept, int skip, int take, Boolean active) {
		departments.findById(dept).orElseThrow();
		return DtoModels.PagedResultDto.slice(
				categories.findAll().stream()
						.filter(c -> c.getDepartmentId().equals(dept))
						.filter(active(Entities.Category::isActive, active))
						.map(EntityViews::of)
						.toList(),
				skip,
				take);
	}

	public DtoModels.PagedResultDto<Map<String, Object>> subCategories(UUID category, int skip, int take, Boolean active) {
		categories.findById(category).orElseThrow();
		return DtoModels.PagedResultDto.slice(
				subCategories.findAll().stream()
						.filter(s -> s.getCategoryId().equals(category))
						.filter(active(Entities.SubCategory::isActive, active))
						.map(EntityViews::of)
						.toList(),
				skip,
				take);
	}

	public DtoModels.PagedResultDto<Map<String, Object>> departmentSubCategories(
			UUID dept, int skip, int take, Boolean active) {
		Set<UUID> categoryIds = categories.findAll().stream()
				.filter(c -> c.getDepartmentId().equals(dept))
				.map(Entities.Category::getId)
				.collect(Collectors.toSet());
		return DtoModels.PagedResultDto.slice(
				subCategories.findAll().stream()
						.filter(s -> categoryIds.contains(s.getCategoryId()))
						.filter(active(Entities.SubCategory::isActive, active))
						.map(EntityViews::of)
						.toList(),
				skip,
				take);
	}

	@Transactional
	public Map<String, Object> create(
			String name,
			String description,
			String alias,
			AppEnums.DepartmentCode code,
			int sort,
			boolean active) {
		UUID actor = current.id();
		UUID org = users.findById(actor).orElseThrow().getOrganizationId();
		var department = new Entities.Department();
		department.setOrganizationId(org);
		department.setName(name);
		department.setDescription(description);
		department.setEmailAlias(alias);
		department.setCode(code == null ? AppEnums.DepartmentCode.General : code);
		department.setSortOrder(sort);
		department.setActive(active);
		department.setCreatedBy(actor);
		return EntityViews.of(departments.save(department));
	}

	@Transactional
	public Map<String, Object> update(
			UUID id, String name, String description, String alias, int sort, boolean active) {
		var department = departments.findById(id).orElseThrow();
		department.setName(name);
		department.setDescription(description);
		department.setEmailAlias(alias);
		department.setSortOrder(sort);
		department.setActive(active);
		department.touch(current.id());
		return EntityViews.of(departments.save(department));
	}

	@Transactional
	public Map<String, Object> addCategory(UUID dept, String name, String description, boolean active) {
		var department = departments.findById(dept).orElseThrow();
		var category = new Entities.Category();
		category.setOrganizationId(department.getOrganizationId());
		category.setDepartmentId(dept);
		category.setName(name);
		category.setDescription(description);
		category.setActive(active);
		category.setCreatedBy(current.id());
		return EntityViews.of(categories.save(category));
	}

	@Transactional
	public Map<String, Object> updateCategory(UUID id, String name, String description, boolean active) {
		var category = categories.findById(id).orElseThrow();
		category.setName(name);
		category.setDescription(description);
		category.setActive(active);
		category.touch(current.id());
		return EntityViews.of(categories.save(category));
	}

	@Transactional
	public Map<String, Object> addSubCategory(
			UUID categoryId, String name, boolean active, Integer response, Integer resolution) {
		var category = categories.findById(categoryId).orElseThrow();
		var subCategory = new Entities.SubCategory();
		subCategory.setOrganizationId(category.getOrganizationId());
		subCategory.setCategoryId(categoryId);
		subCategory.setName(name);
		subCategory.setActive(active);
		subCategory.setFirstResponseMinutes(response);
		subCategory.setResolutionMinutes(resolution);
		subCategory.setCreatedBy(current.id());
		return EntityViews.of(subCategories.save(subCategory));
	}

	@Transactional
	public Map<String, Object> updateSubCategory(
			UUID id, String name, boolean active, Integer response, Integer resolution) {
		var subCategory = subCategories.findById(id).orElseThrow();
		subCategory.setName(name);
		subCategory.setActive(active);
		subCategory.setFirstResponseMinutes(response);
		subCategory.setResolutionMinutes(resolution);
		subCategory.touch(current.id());
		return EntityViews.of(subCategories.save(subCategory));
	}

	@Transactional
	public void deleteDepartment(UUID id) {
		var department = departments.findById(id).orElseThrow();
		department.softDelete(current.id());
		departments.save(department);
	}

	@Transactional
	public void deleteCategory(UUID id) {
		var category = categories.findById(id).orElseThrow();
		category.softDelete(current.id());
		categories.save(category);
	}

	@Transactional
	public void deleteSubCategory(UUID id) {
		var subCategory = subCategories.findById(id).orElseThrow();
		subCategory.softDelete(current.id());
		subCategories.save(subCategory);
	}

	public Map<String, Object> seed() {
		return Map.of(
				"createdDepartments", 0,
				"createdCategories", 0,
				"createdSubCategories", 0,
				"message", "Existing taxonomy preserved.");
	}

	private <E> Predicate<E> active(Function<E, Boolean> getter, Boolean value) {
		return entity -> value == null || getter.apply(entity) == value;
	}
}
