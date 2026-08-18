package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.SlaEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SlaEventRepository extends JpaRepository<SlaEvent, UUID> {
	List<SlaEvent> findByTicketSlaClockIdIn(List<UUID> clockIds);
}
