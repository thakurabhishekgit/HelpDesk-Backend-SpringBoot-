package com.newmark.ehts.domain.entity;

import jakarta.persistence.Column;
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
@Table(name = "SubCategories")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class SubCategory extends AuditableEntity {
	@Column(name = "CategoryId", nullable = false)
	private UUID categoryId;

	@Column(name = "Name", nullable = false, length = 200)
	private String name;

	@Column(name = "IsActive", nullable = false)
	private boolean isActive = true;

	@Column(name = "FirstResponseMinutes")
	private Integer firstResponseMinutes;

	@Column(name = "ResolutionMinutes")
	private Integer resolutionMinutes;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "CategoryId", insertable = false, updatable = false)
	private Category category;
}
