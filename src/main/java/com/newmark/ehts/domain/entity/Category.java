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

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "Categories")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class Category extends AuditableEntity {
	@Column(name = "DepartmentId", nullable = false)
	private UUID departmentId;

	@Column(name = "Name", nullable = false, length = 200)
	private String name;

	@Column(name = "Description", length = 1000)
	private String description;

	@Column(name = "IsActive", nullable = false)
	private boolean isActive = true;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "DepartmentId", insertable = false, updatable = false)
	private Department department;

	@OneToMany(mappedBy = "category")
	private List<SubCategory> subCategories = new ArrayList<>();
}
