package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.UserDepartmentAccess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface UserDepartmentAccessRepository
		extends JpaRepository<UserDepartmentAccess, UUID>, JpaSpecificationExecutor<UserDepartmentAccess> {
	List<UserDepartmentAccess> findByUserId(UUID userId);

	List<UserDepartmentAccess> findByDepartmentId(UUID departmentId);
}
