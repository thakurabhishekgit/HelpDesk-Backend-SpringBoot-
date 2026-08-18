package com.newmark.ehts.domain.entity;

import com.newmark.ehts.domain.enums.IncidentSeverity;
import com.newmark.ehts.domain.enums.IncidentStatus;
import com.newmark.ehts.domain.enums.TicketVisibility;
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
@Table(name = "Incidents")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class Incident extends AuditableEntity {
	@Column(name = "IncidentNumber", nullable = false, length = 50)
	private String incidentNumber;

	@Column(name = "Title", nullable = false, length = 500)
	private String title;

	@Column(name = "Description", nullable = false)
	private String description;

	@Convert(converter = IntEnumConverter.IncidentStatusConv.class)
	@Column(name = "Status", nullable = false)
	private IncidentStatus status = IncidentStatus.New;

	@Convert(converter = IntEnumConverter.IncidentSeverityConv.class)
	@Column(name = "Severity", nullable = false)
	private IncidentSeverity severity;

	@Convert(converter = IntEnumConverter.TicketVisibilityConv.class)
	@Column(name = "Visibility", nullable = false)
	private TicketVisibility visibility = TicketVisibility.Public;

	@Column(name = "OwnerDepartmentId", nullable = false)
	private UUID ownerDepartmentId;

	@Column(name = "AssignedToUserId")
	private UUID assignedToUserId;

	@Column(name = "AffectedUsersCount", nullable = false)
	private int affectedUsersCount;

	@Column(name = "IdentifiedAt")
	private Instant identifiedAt;

	@Column(name = "ResolvedAt")
	private Instant resolvedAt;

	@Column(name = "ClosedAt")
	private Instant closedAt;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "OwnerDepartmentId", insertable = false, updatable = false)
	private Department ownerDepartment;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "AssignedToUserId", insertable = false, updatable = false)
	private User assignedTo;
}
