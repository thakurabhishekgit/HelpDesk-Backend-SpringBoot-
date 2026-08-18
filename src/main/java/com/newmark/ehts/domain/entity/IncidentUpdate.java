package com.newmark.ehts.domain.entity;

import com.newmark.ehts.domain.enums.IncidentStatus;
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
@Table(name = "IncidentUpdates")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class IncidentUpdate extends AuditableEntity {
	@Column(name = "IncidentId", nullable = false)
	private UUID incidentId;

	@Column(name = "Message", nullable = false)
	private String message;

	@Column(name = "IsPublic", nullable = false)
	private boolean isPublic = true;

	@Column(name = "AuthorUserId", nullable = false)
	private UUID authorUserId;

	@Convert(converter = IntEnumConverter.IncidentStatusConv.class)
	@Column(name = "StatusChange")
	private IncidentStatus statusChange;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "IncidentId", insertable = false, updatable = false)
	private Incident incident;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "AuthorUserId", insertable = false, updatable = false)
	private User author;
}
