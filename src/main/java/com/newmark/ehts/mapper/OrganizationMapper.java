package com.newmark.ehts.mapper;

import com.newmark.ehts.domain.entity.Organization;
import com.newmark.ehts.dto.common.AuditMetadataDto;
import com.newmark.ehts.dto.org.OrganizationDetailDto;
import com.newmark.ehts.dto.org.OrganizationSummaryDetailDto;
import org.springframework.stereotype.Component;

@Component
public class OrganizationMapper {
	public OrganizationSummaryDetailDto toSummary(Organization organization, int userCount, int departmentCount) {
		return new OrganizationSummaryDetailDto(
				organization.getId(),
				organization.getCode(),
				organization.getName(),
				organization.isActive(),
				userCount,
				departmentCount,
				AuditMetadataDto.from(organization));
	}

	public OrganizationDetailDto toDetail(
			Organization organization, int userCount, int departmentCount, int activeTicketCount) {
		return new OrganizationDetailDto(
				organization.getId(),
				organization.getCode(),
				organization.getName(),
				organization.isActive(),
				userCount,
				departmentCount,
				activeTicketCount,
				AuditMetadataDto.from(organization));
	}
}
