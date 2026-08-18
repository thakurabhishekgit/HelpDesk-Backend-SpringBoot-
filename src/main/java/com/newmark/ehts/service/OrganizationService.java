package com.newmark.ehts.service;

import com.newmark.ehts.domain.entity.Entities;
import com.newmark.ehts.dto.common.DtoModels;
import com.newmark.ehts.repository.OrganizationRepository;
import com.newmark.ehts.repository.UserRepository;
import com.newmark.ehts.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
public class OrganizationService {
	private final OrganizationRepository organizations;
	private final UserRepository users;
	private final CurrentUser current;

	public OrganizationService(
			OrganizationRepository organizations, UserRepository users, CurrentUser current) {
		this.organizations = organizations;
		this.users = users;
		this.current = current;
	}

	public DtoModels.PagedResultDto<Map<String, Object>> list(int skip, int take, Boolean active) {
		return DtoModels.PagedResultDto.slice(
				organizations.findAll().stream()
						.filter(org -> active == null || org.isActive() == active)
						.map(this::view)
						.toList(),
				skip,
				take);
	}

	public Map<String, Object> get(UUID id) {
		return view(organizations.findById(id).orElseThrow());
	}

	@Transactional
	public Map<String, Object> create(String code, String name, boolean active) {
		boolean exists = organizations.findAll().stream().anyMatch(org -> org.getCode().equalsIgnoreCase(code));
		if (exists) {
			throw new IllegalStateException("Organization code already exists.");
		}
		var organization = new Entities.Organization();
		organization.setOrganizationId(organization.getId());
		organization.setCode(code);
		organization.setName(name);
		organization.setActive(active);
		organization.setCreatedBy(current.id());
		return view(organizations.save(organization));
	}

	@Transactional
	public Map<String, Object> update(UUID id, String name, boolean active) {
		var organization = organizations.findById(id).orElseThrow();
		organization.setName(name);
		organization.setActive(active);
		organization.touch(current.id());
		return view(organizations.save(organization));
	}

	private Map<String, Object> view(Entities.Organization organization) {
		var view = EntityViews.of(organization);
		long userCount = users.findAll().stream()
				.filter(user -> user.getOrganizationId().equals(organization.getId()))
				.count();
		view.put("userCount", userCount);
		return view;
	}
}
