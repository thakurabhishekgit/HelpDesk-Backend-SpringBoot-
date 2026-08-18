package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.TicketHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TicketHistoryRepository extends JpaRepository<TicketHistory, UUID> {
	List<TicketHistory> findByTicketId(UUID ticketId);
}
