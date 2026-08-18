package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.TicketIncidentLink;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TicketIncidentLinkRepository extends JpaRepository<TicketIncidentLink, UUID> {
	List<TicketIncidentLink> findByIncidentId(UUID incidentId);

	List<TicketIncidentLink> findByTicketId(UUID ticketId);

	Optional<TicketIncidentLink> findByIncidentIdAndTicketId(UUID incidentId, UUID ticketId);
}
