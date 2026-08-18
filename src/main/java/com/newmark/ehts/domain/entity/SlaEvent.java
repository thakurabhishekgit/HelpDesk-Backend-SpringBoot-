package com.newmark.ehts.domain.entity;

import com.newmark.ehts.domain.enums.SlaEventType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "SlaEvents")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class SlaEvent extends AuditableEntity {
	@Column(name = "TicketSlaClockId", nullable = false)
	private UUID ticketSlaClockId;

	@Convert(converter = IntEnumConverter.SlaEventTypeConv.class)
	@Column(name = "EventType", nullable = false)
	private SlaEventType eventType;

	@Column(name = "OccurredAt", nullable = false)
	private Instant occurredAt;

	@Column(name = "Details")
	private String details;
}
