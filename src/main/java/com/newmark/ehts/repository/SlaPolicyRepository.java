package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.SlaPolicy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SlaPolicyRepository extends JpaRepository<SlaPolicy, UUID> {}
