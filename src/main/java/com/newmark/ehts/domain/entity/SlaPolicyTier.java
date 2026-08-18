package com.newmark.ehts.domain.entity;

import com.newmark.ehts.domain.enums.RequesterRoleTier;
import com.newmark.ehts.domain.enums.TicketPriority;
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
@Table(name = "SlaPolicyTiers")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class SlaPolicyTier extends AuditableEntity {
	@Column(name = "SlaPolicyId", nullable = false)
	private UUID slaPolicyId;

	@Convert(converter = IntEnumConverter.RequesterRoleTierConv.class)
	@Column(name = "RequesterRoleTier", nullable = false)
	private RequesterRoleTier requesterRoleTier;

	@Convert(converter = IntEnumConverter.TicketPriorityConv.class)
	@Column(name = "Priority", nullable = false)
	private TicketPriority priority;

	@Column(name = "FirstResponseMinutes", nullable = false)
	private int firstResponseMinutes;

	@Column(name = "ResolutionMinutes", nullable = false)
	private int resolutionMinutes;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "SlaPolicyId", insertable = false, updatable = false)
	private SlaPolicy policy;
}
