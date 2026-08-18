package com.newmark.ehts.service;

import com.newmark.ehts.domain.entity.Category;
import com.newmark.ehts.domain.entity.Department;
import com.newmark.ehts.domain.entity.SubCategory;
import com.newmark.ehts.domain.entity.User;
import com.newmark.ehts.domain.entity.UserDepartmentAccess;
import com.newmark.ehts.domain.enums.DepartmentCode;
import com.newmark.ehts.domain.enums.UserRole;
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
import com.newmark.ehts.mapper.DepartmentMapper;
import com.newmark.ehts.mapper.UserMapper;
import com.newmark.ehts.repository.CategoryRepository;
import com.newmark.ehts.repository.DepartmentRepository;
import com.newmark.ehts.repository.SubCategoryRepository;
import com.newmark.ehts.repository.UserDepartmentAccessRepository;
import com.newmark.ehts.repository.UserRepository;
import com.newmark.ehts.repository.UserRoleAssignmentRepository;
import com.newmark.ehts.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DepartmentService {
	private final DepartmentRepository departments;
	private final CategoryRepository categories;
	private final SubCategoryRepository subCategories;
	private final UserRepository users;
	private final UserRoleAssignmentRepository roles;
	private final UserDepartmentAccessRepository access;
	private final CurrentUser current;
	private final DepartmentMapper mapper;
	private final UserMapper userMapper;

	public DepartmentService(
			DepartmentRepository departments,
			CategoryRepository categories,
			SubCategoryRepository subCategories,
			UserRepository users,
			UserRoleAssignmentRepository roles,
			UserDepartmentAccessRepository access,
			CurrentUser current,
			DepartmentMapper mapper,
			UserMapper userMapper) {
		this.departments = departments;
		this.categories = categories;
		this.subCategories = subCategories;
		this.users = users;
		this.roles = roles;
		this.access = access;
		this.current = current;
		this.mapper = mapper;
		this.userMapper = userMapper;
	}

	public PagedResultDto<DepartmentSummaryDetailDto> list(int skip, int take, Boolean active) {
		List<DepartmentSummaryDetailDto> items = departments.findAll().stream()
				.filter(d -> active == null || d.isActive() == active)
				.map(d -> mapper.toSummary(
						d,
						(int) categories.findAll().stream().filter(c -> c.getDepartmentId().equals(d.getId())).count()))
				.toList();
		return PagedResultDto.slice(items, skip, take);
	}

	public DepartmentDetailDto get(UUID id) {
		Department department = departments.findById(id).orElseThrow(() -> new NoSuchElementException("Department not found."));
		return mapper.toDetail(department, categoryDetails(id));
	}

	public CategoryDetailDto category(UUID id) {
		Category category = categories.findById(id).orElseThrow(() -> new NoSuchElementException("Category not found."));
		return mapper.toCategoryDetail(category, subDetails(id));
	}

	public SubCategoryDetailDto subCategory(UUID id) {
		return mapper.toSubCategory(
				subCategories.findById(id).orElseThrow(() -> new NoSuchElementException("Sub-category not found.")));
	}

	public PagedResultDto<CategorySummaryDetailDto> categories(UUID dept, int skip, int take, Boolean active) {
		departments.findById(dept).orElseThrow();
		var items = categories.findAll().stream()
				.filter(c -> c.getDepartmentId().equals(dept))
				.filter(c -> active == null || c.isActive() == active)
				.map(c -> mapper.toCategorySummary(
						c, (int) subCategories.findAll().stream().filter(s -> s.getCategoryId().equals(c.getId())).count()))
				.toList();
		return PagedResultDto.slice(items, skip, take);
	}

	public PagedResultDto<SubCategorySummaryDetailDto> subCategories(UUID categoryId, int skip, int take, Boolean active) {
		Category category = categories.findById(categoryId).orElseThrow();
		var items = subCategories.findAll().stream()
				.filter(s -> s.getCategoryId().equals(categoryId))
				.filter(s -> active == null || s.isActive() == active)
				.map(s -> mapper.toSubCategorySummary(s, category))
				.toList();
		return PagedResultDto.slice(items, skip, take);
	}

	public PagedResultDto<SubCategorySummaryDetailDto> departmentSubCategories(UUID dept, int skip, int take, Boolean active) {
		Set<UUID> categoryIds = categories.findAll().stream()
				.filter(c -> c.getDepartmentId().equals(dept))
				.map(Category::getId)
				.collect(Collectors.toSet());
		var catMap = categories.findAll().stream().collect(Collectors.toMap(Category::getId, c -> c));
		var items = subCategories.findAll().stream()
				.filter(s -> categoryIds.contains(s.getCategoryId()))
				.filter(s -> active == null || s.isActive() == active)
				.map(s -> mapper.toSubCategorySummary(s, catMap.get(s.getCategoryId())))
				.toList();
		return PagedResultDto.slice(items, skip, take);
	}

	@Transactional
	public DepartmentDetailDto create(CreateDepartmentRequest request) {
		UUID actor = current.id();
		UUID org = users.findById(actor).orElseThrow().getOrganizationId();
		var department = new Department();
		department.setOrganizationId(org);
		department.setName(request.name());
		department.setDescription(request.description());
		department.setEmailAlias(request.emailAlias());
		department.setCode(request.code() == null ? DepartmentCode.General : request.code());
		department.setSortOrder(request.sortOrder());
		department.setActive(request.isActive());
		department.setCreatedBy(actor);
		departments.save(department);
		if (request.categories() != null) {
			for (var catReq : request.categories()) {
				var category = new Category();
				category.setOrganizationId(org);
				category.setDepartmentId(department.getId());
				category.setName(catReq.name());
				category.setDescription(catReq.description());
				category.setActive(true);
				category.setCreatedBy(actor);
				categories.save(category);
				if (catReq.subCategories() != null) {
					for (String name : catReq.subCategories()) {
						var sub = new SubCategory();
						sub.setOrganizationId(org);
						sub.setCategoryId(category.getId());
						sub.setName(name);
						sub.setActive(true);
						sub.setCreatedBy(actor);
						subCategories.save(sub);
					}
				}
			}
		}
		return get(department.getId());
	}

	@Transactional
	public DepartmentDetailDto update(UUID id, UpdateDepartmentRequest request) {
		var department = departments.findById(id).orElseThrow();
		department.setName(request.name());
		department.setDescription(request.description());
		department.setEmailAlias(request.emailAlias());
		department.setSortOrder(request.sortOrder());
		department.setActive(request.isActive());
		department.touch(current.id());
		departments.save(department);
		return get(id);
	}

	@Transactional
	public CategoryDetailDto addCategory(UUID dept, CreateCategoryRequest request) {
		var department = departments.findById(dept).orElseThrow();
		var category = new Category();
		category.setOrganizationId(department.getOrganizationId());
		category.setDepartmentId(dept);
		category.setName(request.name());
		category.setDescription(request.description());
		category.setActive(request.isActive());
		category.setCreatedBy(current.id());
		return mapper.toCategoryDetail(categories.save(category), List.of());
	}

	@Transactional
	public CategoryDetailDto updateCategory(UUID id, UpdateCategoryRequest request) {
		var category = categories.findById(id).orElseThrow();
		category.setName(request.name());
		category.setDescription(request.description());
		category.setActive(request.isActive());
		category.touch(current.id());
		return mapper.toCategoryDetail(categories.save(category), subDetails(id));
	}

	@Transactional
	public SubCategoryDetailDto addSubCategory(UUID categoryId, CreateSubCategoryRequest request) {
		var category = categories.findById(categoryId).orElseThrow();
		var sub = new SubCategory();
		sub.setOrganizationId(category.getOrganizationId());
		sub.setCategoryId(categoryId);
		sub.setName(request.name());
		sub.setActive(request.isActive());
		sub.setCreatedBy(current.id());
		return mapper.toSubCategory(subCategories.save(sub));
	}

	@Transactional
	public SubCategoryDetailDto updateSubCategory(UUID id, UpdateSubCategoryRequest request) {
		var sub = subCategories.findById(id).orElseThrow();
		sub.setName(request.name());
		sub.setActive(request.isActive());
		sub.touch(current.id());
		return mapper.toSubCategory(subCategories.save(sub));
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
		var sub = subCategories.findById(id).orElseThrow();
		sub.softDelete(current.id());
		subCategories.save(sub);
	}

	public SeedTaxonomyResultDto seed() {
		return new SeedTaxonomyResultDto(0, 0, 0);
	}

	public List<DepartmentAgentCandidateDetailDto> agentCandidates(UUID departmentId, String search, int take) {
		departments.findById(departmentId).orElseThrow();
		Set<UUID> withAccess = access.findByDepartmentId(departmentId).stream()
				.map(UserDepartmentAccess::getUserId)
				.collect(Collectors.toSet());
		String q = search == null ? "" : search.toLowerCase(Locale.ROOT);
		return users.findAll().stream()
				.filter(User::isActive)
				.filter(u -> q.isBlank()
						|| u.getEmail().toLowerCase(Locale.ROOT).contains(q)
						|| u.getDisplayName().toLowerCase(Locale.ROOT).contains(q))
				.filter(u -> roles.findByUserId(u.getId()).stream()
						.anyMatch(r -> r.isCurrentlyActive() && r.getRole() != UserRole.Employee))
				.limit(Math.clamp(take, 1, 50))
				.map(u -> userMapper.toCandidate(u, roles.findByUserId(u.getId()), withAccess.contains(u.getId())))
				.toList();
	}

	@Transactional
	public AgentUserDetailDto addAgent(UUID departmentId, AddDepartmentAgentRequest request) {
		Department department = departments.findById(departmentId).orElseThrow();
		User user = users.findById(request.userId()).orElseThrow();
		boolean exists = access.findByDepartmentId(departmentId).stream().anyMatch(a -> a.getUserId().equals(user.getId()));
		if (!exists) {
			var item = new UserDepartmentAccess();
			item.setOrganizationId(department.getOrganizationId());
			item.setUserId(user.getId());
			item.setDepartmentId(departmentId);
			item.setPrimaryQueue(request.isPrimaryQueue());
			item.setCreatedBy(current.id());
			access.save(item);
		}
		return userMapper.toAgent(user, request.isPrimaryQueue());
	}

	private List<CategoryDetailDto> categoryDetails(UUID departmentId) {
		return categories.findAll().stream()
				.filter(c -> c.getDepartmentId().equals(departmentId))
				.map(c -> mapper.toCategoryDetail(c, subDetails(c.getId())))
				.toList();
	}

	private List<SubCategoryDetailDto> subDetails(UUID categoryId) {
		return subCategories.findAll().stream()
				.filter(s -> s.getCategoryId().equals(categoryId))
				.map(mapper::toSubCategory)
				.toList();
	}
}
