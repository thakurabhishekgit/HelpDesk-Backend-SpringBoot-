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
@Table(name = "UserDepartmentAccess")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class UserDepartmentAccess extends AuditableEntity {
	@Column(name = "UserId", nullable = false)
	private UUID userId;

	@Column(name = "DepartmentId", nullable = false)
	private UUID departmentId;

	@Column(name = "IsPrimaryQueue", nullable = false)
	private boolean isPrimaryQueue;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "UserId", insertable = false, updatable = false)
	private User user;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "DepartmentId", insertable = false, updatable = false)
	private Department department;
}
