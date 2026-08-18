package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.TicketSlaClock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TicketSlaClockRepository extends JpaRepository<TicketSlaClock, UUID> {
	List<TicketSlaClock> findByTicketId(UUID ticketId);

	List<TicketSlaClock> findByIsBreached(boolean breached);
}
