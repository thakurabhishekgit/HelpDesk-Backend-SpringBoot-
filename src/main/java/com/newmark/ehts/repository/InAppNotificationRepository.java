package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.Entities;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.UUID;

public interface InAppNotificationRepository extends JpaRepository<Entities.InAppNotification, UUID>, JpaSpecificationExecutor<Entities.InAppNotification> {}

