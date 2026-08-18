package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.Entities;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<Entities.User, UUID>, JpaSpecificationExecutor<Entities.User> {
	Optional<Entities.User> findByEmailIgnoreCase(String email);
	Optional<Entities.User> findByEntraObjectId(String entraObjectId);
}
