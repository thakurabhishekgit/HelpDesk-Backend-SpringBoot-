package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.TicketFollower;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TicketFollowerRepository extends JpaRepository<TicketFollower, UUID> {
	List<TicketFollower> findByTicketId(UUID ticketId);

	List<TicketFollower> findByUserId(UUID userId);

	Optional<TicketFollower> findByTicketIdAndUserId(UUID ticketId, UUID userId);
}
