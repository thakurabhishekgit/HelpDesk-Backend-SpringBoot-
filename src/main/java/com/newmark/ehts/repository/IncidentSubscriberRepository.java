package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.IncidentSubscriber;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IncidentSubscriberRepository extends JpaRepository<IncidentSubscriber, UUID> {
	List<IncidentSubscriber> findByIncidentId(UUID incidentId);

	List<IncidentSubscriber> findByUserId(UUID userId);

	Optional<IncidentSubscriber> findByIncidentIdAndUserId(UUID incidentId, UUID userId);
}
