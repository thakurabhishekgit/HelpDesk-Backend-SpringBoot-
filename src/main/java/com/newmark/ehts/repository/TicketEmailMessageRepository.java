package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.TicketEmailMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TicketEmailMessageRepository extends JpaRepository<TicketEmailMessage, UUID> {
	List<TicketEmailMessage> findByTicketId(UUID ticketId);
}
