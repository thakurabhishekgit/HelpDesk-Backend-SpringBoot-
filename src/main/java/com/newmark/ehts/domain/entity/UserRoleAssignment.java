package com.newmark.ehts.domain.entity;

import com.newmark.ehts.domain.enums.UserRole;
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

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "UserRoleAssignments")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class UserRoleAssignment extends AuditableEntity {
	@Column(name = "UserId", nullable = false)
	private UUID userId;

	@Convert(converter = IntEnumConverter.UserRoleConv.class)
	@Column(name = "Role", nullable = false)
	private UserRole role;

	@Column(name = "EffectiveFrom")
	private Instant effectiveFrom;

	@Column(name = "EffectiveTo")
	private Instant effectiveTo;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "UserId", insertable = false, updatable = false)
	private User user;

	public boolean isCurrentlyActive() {
		Instant now = Instant.now();
		return (effectiveFrom == null || !effectiveFrom.isAfter(now))
				&& (effectiveTo == null || effectiveTo.isAfter(now));
	}
}
