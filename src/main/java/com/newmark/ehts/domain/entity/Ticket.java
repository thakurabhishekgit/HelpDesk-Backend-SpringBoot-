package com.newmark.ehts.domain.entity;

import com.newmark.ehts.domain.enums.RequesterRoleTier;
import com.newmark.ehts.domain.enums.TicketPriority;
import com.newmark.ehts.domain.enums.TicketSource;
import com.newmark.ehts.domain.enums.TicketStatus;
import com.newmark.ehts.domain.enums.TicketVisibility;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "Tickets")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class Ticket extends AuditableEntity {
	@Column(name = "TicketNumber", nullable = false, length = 50)
	private String ticketNumber;

	@Column(name = "Subject", nullable = false, length = 500)
	private String subject;

	@Column(name = "Description", nullable = false)
	private String description;

	@Convert(converter = IntEnumConverter.TicketStatusConv.class)
	@Column(name = "Status", nullable = false)
	private TicketStatus status = TicketStatus.New;

	@Convert(converter = IntEnumConverter.TicketPriorityConv.class)
	@Column(name = "Priority", nullable = false)
	private TicketPriority priority;

	@Convert(converter = IntEnumConverter.TicketVisibilityConv.class)
	@Column(name = "Visibility", nullable = false)
	private TicketVisibility visibility;

	@Convert(converter = IntEnumConverter.TicketSourceConv.class)
	@Column(name = "Source", nullable = false)
	private TicketSource source;

	@Column(name = "RequesterId", nullable = false)
	private UUID requesterId;

	@Convert(converter = IntEnumConverter.RequesterRoleTierConv.class)
	@Column(name = "RequesterRoleTierAtCreation", nullable = false)
	private RequesterRoleTier requesterRoleTierAtCreation;

	@Column(name = "AssignedDepartmentId", nullable = false)
	private UUID assignedDepartmentId;

	@Column(name = "AssignedToUserId")
	private UUID assignedToUserId;

	@Column(name = "CategoryId")
	private UUID categoryId;

	@Column(name = "SubCategoryId")
	private UUID subCategoryId;

	@Column(name = "ResolvedAt")
	private Instant resolvedAt;

	@Column(name = "ClosedAt")
	private Instant closedAt;

	@Column(name = "ResolvedByUserId")
	private UUID resolvedByUserId;

	@Column(name = "ClosedByUserId")
	private UUID closedByUserId;

	@Column(name = "ResolutionNotes")
	private String resolutionNotes;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "RequesterId", insertable = false, updatable = false)
	private User requester;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "AssignedDepartmentId", insertable = false, updatable = false)
	private Department assignedDepartment;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "AssignedToUserId", insertable = false, updatable = false)
	private User assignedTo;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ResolvedByUserId", insertable = false, updatable = false)
	private User resolvedBy;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ClosedByUserId", insertable = false, updatable = false)
	private User closedBy;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "CategoryId", insertable = false, updatable = false)
	private Category category;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "SubCategoryId", insertable = false, updatable = false)
	private SubCategory subCategory;

	@OneToMany(mappedBy = "ticket")
	private List<TicketComment> comments = new ArrayList<>();

	@OneToMany(mappedBy = "ticket")
	private List<TicketHistory> history = new ArrayList<>();

	@OneToMany(mappedBy = "ticket")
	private List<TicketAttachment> attachments = new ArrayList<>();

	@OneToMany(mappedBy = "ticket")
	private List<TicketFollower> followers = new ArrayList<>();

	@OneToMany(mappedBy = "ticket")
	private List<TicketEmailMessage> emailMessages = new ArrayList<>();
}
