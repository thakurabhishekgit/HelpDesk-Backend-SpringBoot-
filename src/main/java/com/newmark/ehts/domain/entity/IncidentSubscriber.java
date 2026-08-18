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

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "IncidentSubscribers")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class IncidentSubscriber extends AuditableEntity {
	@Column(name = "IncidentId", nullable = false)
	private UUID incidentId;

	@Column(name = "UserId", nullable = false)
	private UUID userId;

	@Column(name = "IsAffected", nullable = false)
	private boolean isAffected;

	@Column(name = "SubscribedAt", nullable = false)
	private Instant subscribedAt;

	@Column(name = "SourceTicketId")
	private UUID sourceTicketId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "IncidentId", insertable = false, updatable = false)
	private Incident incident;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "UserId", insertable = false, updatable = false)
	private User user;
}
