package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.KnowledgeArticle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface KnowledgeArticleRepository extends JpaRepository<KnowledgeArticle, UUID> {
	List<KnowledgeArticle> findByIsPublishedTrue();
}
