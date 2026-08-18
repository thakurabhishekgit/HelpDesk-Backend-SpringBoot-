package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.PlatformFeedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PlatformFeedbackRepository extends JpaRepository<PlatformFeedback, UUID> {
	List<PlatformFeedback> findBySubmittedByUserId(UUID userId);
}
