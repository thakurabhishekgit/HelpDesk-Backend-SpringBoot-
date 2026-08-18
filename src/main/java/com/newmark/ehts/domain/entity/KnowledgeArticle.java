package com.newmark.ehts.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "KnowledgeArticles")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class KnowledgeArticle extends AuditableEntity {
	@Column(name = "DepartmentId", nullable = false)
	private UUID departmentId;

	@Column(name = "Title", nullable = false, length = 300)
	private String title;

	@Column(name = "Summary", nullable = false, length = 1000)
	private String summary;

	@Column(name = "BodyMarkdown", nullable = false)
	private String bodyMarkdown;

	@Column(name = "Tags", length = 500)
	private String tags;

	@Column(name = "IsPublished", nullable = false)
	private boolean isPublished;

	@Column(name = "PublishedAt")
	private Instant publishedAt;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "DepartmentId", insertable = false, updatable = false)
	private Department department;

	@OneToMany(mappedBy = "article")
	private List<KnowledgeArticleAttachment> attachments = new ArrayList<>();
}
