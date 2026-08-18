package com.newmark.ehts.service;

import com.newmark.ehts.domain.entity.Organization;
import com.newmark.ehts.dto.common.PagedResultDto;
import com.newmark.ehts.dto.org.CreateOrganizationRequest;
import com.newmark.ehts.dto.org.OrganizationDetailDto;
import com.newmark.ehts.dto.org.OrganizationSummaryDetailDto;
import com.newmark.ehts.dto.org.UpdateOrganizationRequest;
import com.newmark.ehts.mapper.OrganizationMapper;
import com.newmark.ehts.repository.DepartmentRepository;
import com.newmark.ehts.repository.OrganizationRepository;
import com.newmark.ehts.repository.TicketRepository;
import com.newmark.ehts.repository.UserRepository;
import com.newmark.ehts.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class OrganizationService {
	private final OrganizationRepository organizations;
	private final UserRepository users;
	private final DepartmentRepository departments;
	private final TicketRepository tickets;
	private final CurrentUser current;
	private final OrganizationMapper mapper;

	public OrganizationService(
			OrganizationRepository organizations,
			UserRepository users,
			DepartmentRepository departments,
			TicketRepository tickets,
			CurrentUser current,
			OrganizationMapper mapper) {
		this.organizations = organizations;
		this.users = users;
		this.departments = departments;
		this.tickets = tickets;
		this.current = current;
		this.mapper = mapper;
	}

	public PagedResultDto<OrganizationSummaryDetailDto> list(int skip, int take, Boolean active) {
		var items = organizations.findAll().stream()
				.filter(org -> active == null || org.isActive() == active)
				.map(this::toSummary)
				.toList();
		return PagedResultDto.slice(items, skip, take);
	}

	public OrganizationDetailDto get(UUID id) {
		return toDetail(organizations.findById(id).orElseThrow(() -> new NoSuchElementException("Organization not found.")));
	}

	@Transactional
	public OrganizationDetailDto create(CreateOrganizationRequest request) {
		boolean exists = organizations.findAll().stream().anyMatch(org -> org.getCode().equalsIgnoreCase(request.code()));
		if (exists) {
			throw new IllegalStateException("Organization code already exists.");
		}
		var organization = new Organization();
		organization.setOrganizationId(organization.getId());
		organization.setCode(request.code());
		organization.setName(request.name());
		organization.setActive(request.isActive());
		organization.setCreatedBy(current.id());
		return toDetail(organizations.save(organization));
	}

	@Transactional
	public OrganizationDetailDto update(UUID id, UpdateOrganizationRequest request) {
		var organization = organizations.findById(id).orElseThrow();
		organization.setName(request.name());
		organization.setActive(request.isActive());
		organization.touch(current.id());
		return toDetail(organizations.save(organization));
	}

	private OrganizationSummaryDetailDto toSummary(Organization organization) {
		return mapper.toSummary(organization, userCount(organization.getId()), departmentCount(organization.getId()));
	}

	private OrganizationDetailDto toDetail(Organization organization) {
		long activeTickets = tickets.findAll().stream()
				.filter(t -> t.getOrganizationId().equals(organization.getId()) && t.getStatus().isActive())
				.count();
		return mapper.toDetail(
				organization, userCount(organization.getId()), departmentCount(organization.getId()), (int) activeTickets);
	}

	private int userCount(UUID orgId) {
		return (int) users.findAll().stream().filter(u -> u.getOrganizationId().equals(orgId)).count();
	}

	private int departmentCount(UUID orgId) {
		return (int) departments.findAll().stream().filter(d -> d.getOrganizationId().equals(orgId)).count();
	}
}
