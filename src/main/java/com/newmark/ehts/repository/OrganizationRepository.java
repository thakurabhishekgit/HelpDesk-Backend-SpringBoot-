package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface OrganizationRepository extends JpaRepository<Organization, UUID>, JpaSpecificationExecutor<Organization> {
	Optional<Organization> findFirstByIsActiveTrueOrderByCreatedAtAsc();
}
