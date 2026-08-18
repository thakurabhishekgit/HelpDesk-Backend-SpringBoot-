package com.newmark.ehts.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "SlaPolicies")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class SlaPolicy extends AuditableEntity {
	@Column(name = "Name", nullable = false)
	private String name;

	@Column(name = "Description")
	private String description;

	@Column(name = "IsDefault", nullable = false)
	private boolean isDefault;

	@Column(name = "IsActive", nullable = false)
	private boolean isActive = true;

	@Column(name = "WarningThresholdPercent", nullable = false)
	private int warningThresholdPercent = 80;

	@OneToMany(mappedBy = "policy")
	private List<SlaPolicyTier> tiers = new ArrayList<>();
}
