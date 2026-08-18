package com.newmark.ehts.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "Organizations")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class Organization extends AuditableEntity {
	@Column(name = "Code", nullable = false, length = 50)
	private String code;

	@Column(name = "Name", nullable = false, length = 200)
	private String name;

	@Column(name = "IsActive", nullable = false)
	private boolean isActive = true;
}
