package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.IncidentUpdate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface IncidentUpdateRepository extends JpaRepository<IncidentUpdate, UUID> {
	List<IncidentUpdate> findByIncidentId(UUID incidentId);
}
