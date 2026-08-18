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
@Table(name = "TicketIncidentLinks")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class TicketIncidentLink extends AuditableEntity {
	@Column(name = "TicketId", nullable = false)
	private UUID ticketId;

	@Column(name = "IncidentId", nullable = false)
	private UUID incidentId;

	@Column(name = "LinkReason")
	private String linkReason;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "TicketId", insertable = false, updatable = false)
	private Ticket ticket;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "IncidentId", insertable = false, updatable = false)
	private Incident incident;
}
