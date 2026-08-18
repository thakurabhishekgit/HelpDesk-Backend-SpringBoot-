package com.newmark.ehts.service;

import com.newmark.ehts.domain.entity.Department;
import com.newmark.ehts.domain.entity.KnowledgeArticle;
import com.newmark.ehts.domain.entity.KnowledgeArticleAttachment;
import com.newmark.ehts.dto.knowledge.KnowledgeArticleDetailDto;
import com.newmark.ehts.dto.knowledge.KnowledgeArticleSummaryDto;
import com.newmark.ehts.dto.knowledge.KnowledgeAttachmentDto;
import com.newmark.ehts.dto.knowledge.SaveKnowledgeArticleRequest;
import com.newmark.ehts.repository.DepartmentRepository;
import com.newmark.ehts.repository.KnowledgeArticleAttachmentRepository;
import com.newmark.ehts.repository.KnowledgeArticleRepository;
import com.newmark.ehts.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class KnowledgeService {
	private final KnowledgeArticleRepository articles;
	private final KnowledgeArticleAttachmentRepository attachments;
	private final DepartmentRepository departments;
	private final CurrentUser current;

	public KnowledgeService(
			KnowledgeArticleRepository articles,
			KnowledgeArticleAttachmentRepository attachments,
			DepartmentRepository departments,
			CurrentUser current) {
		this.articles = articles;
		this.attachments = attachments;
		this.departments = departments;
		this.current = current;
	}

	public List<KnowledgeArticleSummaryDto> list(boolean includeUnpublished) {
		return articles.findAll().stream()
				.filter(a -> includeUnpublished || a.isPublished())
				.map(this::toSummary)
				.toList();
	}

	public KnowledgeArticleDetailDto get(UUID id, boolean includeUnpublished) {
		var article = articles.findById(id).orElseThrow(() -> new NoSuchElementException("Article not found."));
		if (!includeUnpublished && !article.isPublished()) {
			throw new NoSuchElementException("Article not found.");
		}
		return toDetail(article);
	}

	@Transactional
	public KnowledgeArticleDetailDto create(SaveKnowledgeArticleRequest request) {
		Department department = departments.findById(request.departmentId()).orElseThrow();
		var article = new KnowledgeArticle();
		article.setOrganizationId(department.getOrganizationId());
		apply(article, request);
		article.setCreatedBy(current.id());
		return toDetail(articles.save(article));
	}

	@Transactional
	public KnowledgeArticleDetailDto update(UUID id, SaveKnowledgeArticleRequest request) {
		var article = articles.findById(id).orElseThrow(() -> new NoSuchElementException("Article not found."));
		apply(article, request);
		article.touch(current.id());
		return toDetail(articles.save(article));
	}

	@Transactional
	public KnowledgeArticleDetailDto publish(UUID id, boolean published) {
		var article = articles.findById(id).orElseThrow(() -> new NoSuchElementException("Article not found."));
		article.setPublished(published);
		article.setPublishedAt(published ? Instant.now() : null);
		article.touch(current.id());
		return toDetail(articles.save(article));
	}

	@Transactional
	public void delete(UUID id) {
		var article = articles.findById(id).orElseThrow(() -> new NoSuchElementException("Article not found."));
		article.softDelete(current.id());
		articles.save(article);
	}

	@Transactional
	public KnowledgeAttachmentDto addAttachment(UUID articleId, String fileName, String contentType, long size) {
		var article = articles.findById(articleId).orElseThrow(() -> new NoSuchElementException("Article not found."));
		var attachment = new KnowledgeArticleAttachment();
		attachment.setOrganizationId(article.getOrganizationId());
		attachment.setArticleId(articleId);
		attachment.setFileName(fileName);
		attachment.setContentType(contentType);
		attachment.setFileSizeBytes(size);
		attachment.setStoragePath("stub://knowledge/" + articleId + "/" + UUID.randomUUID());
		attachment.setUploadedByUserId(current.id());
		attachment.setCreatedBy(current.id());
		return toAttachment(attachments.save(attachment));
	}

	public KnowledgeArticleAttachment requireAttachment(UUID articleId, UUID attachmentId) {
		var attachment = attachments.findById(attachmentId).orElseThrow();
		if (!attachment.getArticleId().equals(articleId)) {
			throw new NoSuchElementException();
		}
		return attachment;
	}

	@Transactional
	public void deleteAttachment(UUID articleId, UUID attachmentId) {
		attachments.delete(requireAttachment(articleId, attachmentId));
	}

	private void apply(KnowledgeArticle article, SaveKnowledgeArticleRequest request) {
		article.setDepartmentId(request.departmentId());
		article.setTitle(request.title());
		article.setSummary(request.summary());
		article.setBodyMarkdown(request.bodyMarkdown());
		article.setTags(request.tags() == null ? null : String.join(",", request.tags()));
		article.setPublished(request.isPublished());
		if (request.isPublished() && article.getPublishedAt() == null) {
			article.setPublishedAt(Instant.now());
		}
	}

	private KnowledgeArticleSummaryDto toSummary(KnowledgeArticle article) {
		Department department = departments.findById(article.getDepartmentId()).orElse(null);
		int count = attachments.findByArticleId(article.getId()).size();
		Instant updated = article.getModifiedAt() == null ? article.getCreatedAt() : article.getModifiedAt();
		return new KnowledgeArticleSummaryDto(
				article.getId(),
				article.getTitle(),
				article.getSummary(),
				article.getDepartmentId(),
				department == null ? "Unknown" : department.getName(),
				tags(article),
				article.isPublished(),
				article.getPublishedAt(),
				updated,
				count);
	}

	private KnowledgeArticleDetailDto toDetail(KnowledgeArticle article) {
		Department department = departments.findById(article.getDepartmentId()).orElse(null);
		Instant updated = article.getModifiedAt() == null ? article.getCreatedAt() : article.getModifiedAt();
		return new KnowledgeArticleDetailDto(
				article.getId(),
				article.getTitle(),
				article.getSummary(),
				article.getBodyMarkdown(),
				article.getDepartmentId(),
				department == null ? "Unknown" : department.getName(),
				tags(article),
				article.isPublished(),
				article.getPublishedAt(),
				updated,
				attachments.findByArticleId(article.getId()).stream().map(this::toAttachment).toList());
	}

	private KnowledgeAttachmentDto toAttachment(KnowledgeArticleAttachment attachment) {
		return new KnowledgeAttachmentDto(
				attachment.getId(),
				attachment.getFileName(),
				attachment.getContentType(),
				attachment.getFileSizeBytes(),
				"/api/knowledge/" + attachment.getArticleId() + "/attachments/" + attachment.getId() + "/content",
				attachment.getCreatedAt());
	}

	private static List<String> tags(KnowledgeArticle article) {
		if (article.getTags() == null || article.getTags().isBlank()) {
			return List.of();
		}
		return Arrays.stream(article.getTags().split(",")).map(String::trim).filter(s -> !s.isBlank()).toList();
	}
}
