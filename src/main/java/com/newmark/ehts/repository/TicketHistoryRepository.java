package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.Entities;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.UUID;

public interface TicketHistoryRepository extends JpaRepository<Entities.TicketHistory, UUID>, JpaSpecificationExecutor<Entities.TicketHistory> {}

