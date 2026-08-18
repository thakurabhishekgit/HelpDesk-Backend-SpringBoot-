package com.newmark.ehts.domain.entity;

import com.newmark.ehts.domain.enums.FeedbackCategory;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.util.UUID;

@Entity
@Table(name = "PlatformFeedback")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class PlatformFeedback extends AuditableEntity {
	@Column(name = "SubmittedByUserId", nullable = false)
	private UUID submittedByUserId;

	@Convert(converter = IntEnumConverter.FeedbackCategoryConv.class)
	@Column(name = "Category", nullable = false)
	private FeedbackCategory category = FeedbackCategory.General;

	@Column(name = "Rating")
	private Integer rating;

	@Column(name = "Message", nullable = false)
	private String message;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "SubmittedByUserId", insertable = false, updatable = false)
	private User submittedBy;
}
