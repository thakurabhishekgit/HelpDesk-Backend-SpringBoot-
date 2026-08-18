package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.Entities;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.UUID;

public interface TicketIncidentLinkRepository extends JpaRepository<Entities.TicketIncidentLink, UUID>, JpaSpecificationExecutor<Entities.TicketIncidentLink> {}

