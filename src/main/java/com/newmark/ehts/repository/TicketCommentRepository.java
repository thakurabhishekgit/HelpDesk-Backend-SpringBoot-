package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.TicketComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TicketCommentRepository extends JpaRepository<TicketComment, UUID> {
	List<TicketComment> findByTicketId(UUID ticketId);
}
