package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.Entities;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface OrganizationRepository extends JpaRepository<Entities.Organization, UUID>, JpaSpecificationExecutor<Entities.Organization> {
	Optional<Entities.Organization> findFirstByIsActiveTrueOrderByCreatedAtAsc();
}
