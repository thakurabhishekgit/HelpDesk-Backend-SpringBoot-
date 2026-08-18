package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.Entities;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface UserRoleAssignmentRepository extends JpaRepository<Entities.UserRoleAssignment, UUID>, JpaSpecificationExecutor<Entities.UserRoleAssignment> {
	List<Entities.UserRoleAssignment> findByUserId(UUID userId);
}
