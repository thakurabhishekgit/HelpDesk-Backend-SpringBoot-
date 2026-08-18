package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.Entities;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.UUID;

public interface TicketCommentRepository extends JpaRepository<Entities.TicketComment, UUID>, JpaSpecificationExecutor<Entities.TicketComment> {}

