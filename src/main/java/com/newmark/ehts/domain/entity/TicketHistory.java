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
@Table(name = "TicketHistory")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class TicketHistory extends AuditableEntity {
	@Column(name = "TicketId", nullable = false)
	private UUID ticketId;

	@Column(name = "FieldName", nullable = false, length = 100)
	private String fieldName;

	@Column(name = "OldValue")
	private String oldValue;

	@Column(name = "NewValue")
	private String newValue;

	@Column(name = "ChangedByUserId", nullable = false)
	private UUID changedByUserId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "TicketId", insertable = false, updatable = false)
	private Ticket ticket;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ChangedByUserId", insertable = false, updatable = false)
	private User changedBy;
}
