package com.newmark.ehts.web;

import com.newmark.ehts.domain.enums.AppEnums;
import com.newmark.ehts.service.DepartmentService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/departments")
public class DepartmentsController {
	private final DepartmentService service;

	public DepartmentsController(DepartmentService service) {
		this.service = service;
	}

	@GetMapping
	public Object list(
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take,
			@RequestParam(defaultValue = "true") Boolean isActive) {
		return service.list(skip, take, isActive);
	}

	@PostMapping("/seed-default-taxonomy")
	@PreAuthorize("hasRole('SystemAdmin')")
	public Map<String, Object> seed() {
		return service.seed();
	}

	@GetMapping("/categories/{categoryId}")
	public Map<String, Object> category(@PathVariable UUID categoryId) {
		return service.category(categoryId);
	}

	@GetMapping("/subcategories/{subCategoryId}")
	public Map<String, Object> subCategory(@PathVariable UUID subCategoryId) {
		return service.subCategory(subCategoryId);
	}

	@GetMapping("/{id}")
	public Map<String, Object> get(@PathVariable UUID id) {
		return service.get(id);
	}

	@GetMapping("/{departmentId}/categories")
	public Object categories(
			@PathVariable UUID departmentId,
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take,
			@RequestParam(defaultValue = "true") Boolean isActive) {
		return service.categories(departmentId, skip, take, isActive);
	}

	@GetMapping("/categories/{categoryId}/subcategories")
	public Object subCategories(
			@PathVariable UUID categoryId,
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take,
			@RequestParam(defaultValue = "true") Boolean isActive) {
		return service.subCategories(categoryId, skip, take, isActive);
	}

	@GetMapping("/{departmentId}/subcategories")
	public Object deptSubCategories(
			@PathVariable UUID departmentId,
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take,
			@RequestParam(defaultValue = "true") Boolean isActive) {
		return service.departmentSubCategories(departmentId, skip, take, isActive);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasRole('SystemAdmin')")
	public Map<String, Object> create(@RequestBody DepartmentRequest request) {
		return service.create(
				request.name(),
				request.description(),
				request.emailAlias(),
				request.code(),
				request.sortOrder(),
				request.isActive());
	}

	@PostMapping("/{departmentId}/categories")
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasRole('SystemAdmin')")
	public Map<String, Object> addCategory(
			@PathVariable UUID departmentId, @RequestBody CategoryRequest request) {
		return service.addCategory(departmentId, request.name(), request.description(), request.isActive());
	}

	@PostMapping("/categories/{categoryId}/subcategories")
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasRole('SystemAdmin')")
	public Map<String, Object> addSubCategory(
			@PathVariable UUID categoryId, @RequestBody SubCategoryRequest request) {
		return service.addSubCategory(
				categoryId,
				request.name(),
				request.isActive(),
				request.firstResponseMinutes(),
				request.resolutionMinutes());
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('SystemAdmin')")
	public Map<String, Object> update(@PathVariable UUID id, @RequestBody DepartmentRequest request) {
		return service.update(
				id,
				request.name(),
				request.description(),
				request.emailAlias(),
				request.sortOrder(),
				request.isActive());
	}

	@PutMapping("/categories/{categoryId}")
	@PreAuthorize("hasRole('SystemAdmin')")
	public Map<String, Object> updateCategory(
			@PathVariable UUID categoryId, @RequestBody CategoryRequest request) {
		return service.updateCategory(categoryId, request.name(), request.description(), request.isActive());
	}

	@PutMapping("/subcategories/{subCategoryId}")
	@PreAuthorize("hasRole('SystemAdmin')")
	public Map<String, Object> updateSubCategory(
			@PathVariable UUID subCategoryId, @RequestBody SubCategoryRequest request) {
		return service.updateSubCategory(
				subCategoryId,
				request.name(),
				request.isActive(),
				request.firstResponseMinutes(),
				request.resolutionMinutes());
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@PreAuthorize("hasRole('SystemAdmin')")
	public void delete(@PathVariable UUID id) {
		service.deleteDepartment(id);
	}

	@DeleteMapping("/categories/{categoryId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@PreAuthorize("hasRole('SystemAdmin')")
	public void deleteCategory(@PathVariable UUID categoryId) {
		service.deleteCategory(categoryId);
	}

	@DeleteMapping("/subcategories/{subCategoryId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@PreAuthorize("hasRole('SystemAdmin')")
	public void deleteSubCategory(@PathVariable UUID subCategoryId) {
		service.deleteSubCategory(subCategoryId);
	}

	public record DepartmentRequest(
			String name,
			String description,
			String emailAlias,
			AppEnums.DepartmentCode code,
			int sortOrder,
			boolean isActive) {}

	public record CategoryRequest(String name, String description, boolean isActive) {}

	public record SubCategoryRequest(
			String name, boolean isActive, Integer firstResponseMinutes, Integer resolutionMinutes) {}
}
