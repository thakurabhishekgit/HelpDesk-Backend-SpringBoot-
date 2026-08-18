package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.InAppNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InAppNotificationRepository extends JpaRepository<InAppNotification, UUID> {
	List<InAppNotification> findByUserId(UUID userId);
}
