package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.Entities;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.UUID;

public interface SlaPolicyRepository extends JpaRepository<Entities.SlaPolicy, UUID>, JpaSpecificationExecutor<Entities.SlaPolicy> {}

