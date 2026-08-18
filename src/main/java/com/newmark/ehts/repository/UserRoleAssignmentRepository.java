package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.UserRoleAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface UserRoleAssignmentRepository
		extends JpaRepository<UserRoleAssignment, UUID>, JpaSpecificationExecutor<UserRoleAssignment> {
	List<UserRoleAssignment> findByUserId(UUID userId);
}
