package com.newmark.ehts.web;

import com.newmark.ehts.dto.common.PagedResultDto;
import com.newmark.ehts.dto.department.CategoryDetailDto;
import com.newmark.ehts.dto.department.CategorySummaryDetailDto;
import com.newmark.ehts.dto.department.CreateCategoryRequest;
import com.newmark.ehts.dto.department.CreateDepartmentRequest;
import com.newmark.ehts.dto.department.CreateSubCategoryRequest;
import com.newmark.ehts.dto.department.DepartmentDetailDto;
import com.newmark.ehts.dto.department.DepartmentSummaryDetailDto;
import com.newmark.ehts.dto.department.SeedTaxonomyResultDto;
import com.newmark.ehts.dto.department.SubCategoryDetailDto;
import com.newmark.ehts.dto.department.SubCategorySummaryDetailDto;
import com.newmark.ehts.dto.department.UpdateCategoryRequest;
import com.newmark.ehts.dto.department.UpdateDepartmentRequest;
import com.newmark.ehts.dto.department.UpdateSubCategoryRequest;
import com.newmark.ehts.dto.user.AddDepartmentAgentRequest;
import com.newmark.ehts.dto.user.AgentUserDetailDto;
import com.newmark.ehts.dto.user.DepartmentAgentCandidateDetailDto;
import com.newmark.ehts.security.AuthRoles;
import com.newmark.ehts.service.DepartmentService;
import jakarta.validation.Valid;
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

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/departments")
public class DepartmentsController {
	private final DepartmentService service;

	public DepartmentsController(DepartmentService service) {
		this.service = service;
	}

	@GetMapping
	public PagedResultDto<DepartmentSummaryDetailDto> list(
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take,
			@RequestParam(defaultValue = "true") Boolean isActive) {
		return service.list(skip, take, isActive);
	}

	@PostMapping("/seed-default-taxonomy")
	@PreAuthorize(AuthRoles.ADMIN)
	public SeedTaxonomyResultDto seed() {
		return service.seed();
	}

	@GetMapping("/categories/{categoryId}")
	public CategoryDetailDto category(@PathVariable UUID categoryId) {
		return service.category(categoryId);
	}

	@GetMapping("/subcategories/{subCategoryId}")
	public SubCategoryDetailDto subCategory(@PathVariable UUID subCategoryId) {
		return service.subCategory(subCategoryId);
	}

	@GetMapping("/{departmentId}/agent-candidates")
	@PreAuthorize(AuthRoles.AGENT)
	public List<DepartmentAgentCandidateDetailDto> agentCandidates(
			@PathVariable UUID departmentId,
			@RequestParam(required = false) String search,
			@RequestParam(defaultValue = "20") int take) {
		return service.agentCandidates(departmentId, search, take);
	}

	@PostMapping("/{departmentId}/agents")
	@PreAuthorize(AuthRoles.ADMIN)
	@ResponseStatus(HttpStatus.CREATED)
	public AgentUserDetailDto addAgent(
			@PathVariable UUID departmentId, @Valid @RequestBody AddDepartmentAgentRequest request) {
		return service.addAgent(departmentId, request);
	}

	@GetMapping("/{id}")
	public DepartmentDetailDto get(@PathVariable UUID id) {
		return service.get(id);
	}

	@GetMapping("/{departmentId}/categories")
	public PagedResultDto<CategorySummaryDetailDto> categories(
			@PathVariable UUID departmentId,
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take,
			@RequestParam(defaultValue = "true") Boolean isActive) {
		return service.categories(departmentId, skip, take, isActive);
	}

	@GetMapping("/categories/{categoryId}/subcategories")
	public PagedResultDto<SubCategorySummaryDetailDto> subCategories(
			@PathVariable UUID categoryId,
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take,
			@RequestParam(defaultValue = "true") Boolean isActive) {
		return service.subCategories(categoryId, skip, take, isActive);
	}

	@GetMapping("/{departmentId}/subcategories")
	public PagedResultDto<SubCategorySummaryDetailDto> deptSubCategories(
			@PathVariable UUID departmentId,
			@RequestParam(defaultValue = "0") int skip,
			@RequestParam(defaultValue = "50") int take,
			@RequestParam(defaultValue = "true") Boolean isActive) {
		return service.departmentSubCategories(departmentId, skip, take, isActive);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize(AuthRoles.ADMIN)
	public DepartmentDetailDto create(@Valid @RequestBody CreateDepartmentRequest request) {
		return service.create(request);
	}

	@PostMapping("/{departmentId}/categories")
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize(AuthRoles.ADMIN)
	public CategoryDetailDto addCategory(
			@PathVariable UUID departmentId, @Valid @RequestBody CreateCategoryRequest request) {
		return service.addCategory(departmentId, request);
	}

	@PostMapping("/categories/{categoryId}/subcategories")
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize(AuthRoles.ADMIN)
	public SubCategoryDetailDto addSubCategory(
			@PathVariable UUID categoryId, @Valid @RequestBody CreateSubCategoryRequest request) {
		return service.addSubCategory(categoryId, request);
	}

	@PutMapping("/{id}")
	@PreAuthorize(AuthRoles.ADMIN)
	public DepartmentDetailDto update(@PathVariable UUID id, @Valid @RequestBody UpdateDepartmentRequest request) {
		return service.update(id, request);
	}

	@PutMapping("/categories/{categoryId}")
	@PreAuthorize(AuthRoles.ADMIN)
	public CategoryDetailDto updateCategory(
			@PathVariable UUID categoryId, @Valid @RequestBody UpdateCategoryRequest request) {
		return service.updateCategory(categoryId, request);
	}

	@PutMapping("/subcategories/{subCategoryId}")
	@PreAuthorize(AuthRoles.ADMIN)
	public SubCategoryDetailDto updateSubCategory(
			@PathVariable UUID subCategoryId, @Valid @RequestBody UpdateSubCategoryRequest request) {
		return service.updateSubCategory(subCategoryId, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@PreAuthorize(AuthRoles.ADMIN)
	public void delete(@PathVariable UUID id) {
		service.deleteDepartment(id);
	}

	@DeleteMapping("/categories/{categoryId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@PreAuthorize(AuthRoles.ADMIN)
	public void deleteCategory(@PathVariable UUID categoryId) {
		service.deleteCategory(categoryId);
	}

	@DeleteMapping("/subcategories/{subCategoryId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@PreAuthorize(AuthRoles.ADMIN)
	public void deleteSubCategory(@PathVariable UUID subCategoryId) {
		service.deleteSubCategory(subCategoryId);
	}
}
