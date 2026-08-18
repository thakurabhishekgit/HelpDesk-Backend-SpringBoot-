package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.KnowledgeArticleAttachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface KnowledgeArticleAttachmentRepository extends JpaRepository<KnowledgeArticleAttachment, UUID> {
	List<KnowledgeArticleAttachment> findByArticleId(UUID articleId);
}
