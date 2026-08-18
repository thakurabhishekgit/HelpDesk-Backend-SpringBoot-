package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.SlaPolicyTier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SlaPolicyTierRepository extends JpaRepository<SlaPolicyTier, UUID> {
	List<SlaPolicyTier> findBySlaPolicyId(UUID slaPolicyId);
}
