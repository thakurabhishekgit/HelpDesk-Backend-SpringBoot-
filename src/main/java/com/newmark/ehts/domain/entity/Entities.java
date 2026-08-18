package com.newmark.ehts.domain.entity;

import com.newmark.ehts.domain.enums.AppEnums;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class Entities {
	private Entities() {}

	@Entity
	@Table(name = "Organizations")
	@SQLRestriction("\"IsDeleted\" = false")
	@Getter
	@Setter
	public static class Organization extends AuditableEntity {
		@Column(name = "Code", nullable = false, length = 50)
		private String code;
		@Column(name = "Name", nullable = false, length = 200)
		private String name;
		@Column(name = "IsActive", nullable = false)
		private boolean isActive = true;
	}

	@Entity
	@Table(name = "Users")
	@SQLRestriction("\"IsDeleted\" = false")
	@Getter
	@Setter
	public static class User extends AuditableEntity {
		@Column(name = "EntraObjectId", length = 100)
		private String entraObjectId;
		@Column(name = "Email", nullable = false, length = 256)
		private String email;
		@Column(name = "PasswordHash", length = 500)
		private String passwordHash;
		@Column(name = "DisplayName", nullable = false, length = 200)
		private String displayName;
		@Column(name = "EmployeeId", length = 50)
		private String employeeId;
		@Column(name = "JobTitle", length = 200)
		private String jobTitle;
		@Column(name = "Department", length = 200)
		private String department;
		@Column(name = "OfficeLocation", length = 200)
		private String officeLocation;
		@Column(name = "Phone", length = 50)
		private String phone;
		@Column(name = "ProfilePhoto")
		private byte[] profilePhoto;
		@Column(name = "ProfilePhotoContentType", length = 100)
		private String profilePhotoContentType;
		@Column(name = "PrimaryDepartmentId")
		private UUID primaryDepartmentId;
		@Convert(converter = IntEnumConverter.RequesterRoleTierConv.class)
		@Column(name = "RequesterRoleTier", nullable = false)
		private AppEnums.RequesterRoleTier requesterRoleTier;
		@Column(name = "IsActive", nullable = false)
		private boolean isActive = true;
		@Column(name = "LastLoginAt")
		private Instant lastLoginAt;
		@ManyToOne(fetch = FetchType.LAZY)
		@JoinColumn(name = "OrganizationId", insertable = false, updatable = false)
		private Organization organization;
		@OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
		private List<UserRoleAssignment> roleAssignments = new ArrayList<>();
		@OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
		private List<UserDepartmentAccess> departmentAccess = new ArrayList<>();
	}

	@Entity
	@Table(name = "UserRoleAssignments")
	@SQLRestriction("\"IsDeleted\" = false")
	@Getter
	@Setter
	public static class UserRoleAssignment extends AuditableEntity {
		@Column(name = "UserId", nullable = false)
		private UUID userId;
		@Convert(converter = IntEnumConverter.UserRoleConv.class)
		@Column(name = "Role", nullable = false)
		private AppEnums.UserRole role;
		@Column(name = "EffectiveFrom")
		private Instant effectiveFrom;
		@Column(name = "EffectiveTo")
		private Instant effectiveTo;
		@ManyToOne(fetch = FetchType.LAZY)
		@JoinColumn(name = "UserId", insertable = false, updatable = false)
		private User user;
	}

	@Entity
	@Table(name = "UserDepartmentAccess")
	@SQLRestriction("\"IsDeleted\" = false")
	@Getter
	@Setter
	public static class UserDepartmentAccess extends AuditableEntity {
		@Column(name = "UserId", nullable = false)
		private UUID userId;
		@Column(name = "DepartmentId", nullable = false)
		private UUID departmentId;
		@Column(name = "IsPrimaryQueue", nullable = false)
		private boolean isPrimaryQueue;
		@ManyToOne(fetch = FetchType.LAZY)
		@JoinColumn(name = "UserId", insertable = false, updatable = false)
		private User user;
		@ManyToOne(fetch = FetchType.LAZY)
		@JoinColumn(name = "DepartmentId", insertable = false, updatable = false)
		private Department department;
	}

	@Entity
	@Table(name = "Departments")
	@SQLRestriction("\"IsDeleted\" = false")
	@Getter
	@Setter
	public static class Department extends AuditableEntity {
		@Convert(converter = IntEnumConverter.DepartmentCodeConv.class)
		@Column(name = "Code", nullable = false)
		private AppEnums.DepartmentCode code;
		@Column(name = "Name", nullable = false, length = 200)
		private String name;
		@Column(name = "Description", length = 1000)
		private String description;
		@Column(name = "EmailAlias", length = 256)
		private String emailAlias;
		@Column(name = "IsActive", nullable = false)
		private boolean isActive = true;
		@Column(name = "SortOrder", nullable = false)
		private int sortOrder;
		@OneToMany(mappedBy = "department")
		private List<Category> categories = new ArrayList<>();
	}

	@Entity
	@Table(name = "Categories")
	@SQLRestriction("\"IsDeleted\" = false")
	@Getter
	@Setter
	public static class Category extends AuditableEntity {
		@Column(name = "DepartmentId", nullable = false)
		private UUID departmentId;
		@Column(name = "Name", nullable = false, length = 200)
		private String name;
		@Column(name = "Description", length = 1000)
		private String description;
		@Column(name = "IsActive", nullable = false)
		private boolean isActive = true;
		@ManyToOne(fetch = FetchType.LAZY)
		@JoinColumn(name = "DepartmentId", insertable = false, updatable = false)
		private Department department;
		@OneToMany(mappedBy = "category")
		private List<SubCategory> subCategories = new ArrayList<>();
	}

	@Entity
	@Table(name = "SubCategories")
	@SQLRestriction("\"IsDeleted\" = false")
	@Getter
	@Setter
	public static class SubCategory extends AuditableEntity {
		@Column(name = "CategoryId", nullable = false)
		private UUID categoryId;
		@Column(name = "Name", nullable = false, length = 200)
		private String name;
		@Column(name = "IsActive", nullable = false)
		private boolean isActive = true;
		@Column(name = "FirstResponseMinutes")
		private Integer firstResponseMinutes;
		@Column(name = "ResolutionMinutes")
		private Integer resolutionMinutes;
		@ManyToOne(fetch = FetchType.LAZY)
		@JoinColumn(name = "CategoryId", insertable = false, updatable = false)
		private Category category;
	}

	@Entity
	@Table(name = "Tickets")
	@SQLRestriction("\"IsDeleted\" = false")
	@Getter
	@Setter
	public static class Ticket extends AuditableEntity {
		@Column(name = "TicketNumber", nullable = false, length = 50)
		private String ticketNumber;
		@Column(name = "Subject", nullable = false, length = 500)
		private String subject;
		@Column(name = "Description", nullable = false)
		private String description;
		@Convert(converter = IntEnumConverter.TicketStatusConv.class)
		@Column(name = "Status", nullable = false)
		private AppEnums.TicketStatus status = AppEnums.TicketStatus.New;
		@Convert(converter = IntEnumConverter.TicketPriorityConv.class)
		@Column(name = "Priority", nullable = false)
		private AppEnums.TicketPriority priority;
		@Convert(converter = IntEnumConverter.TicketVisibilityConv.class)
		@Column(name = "Visibility", nullable = false)
		private AppEnums.TicketVisibility visibility;
		@Convert(converter = IntEnumConverter.TicketSourceConv.class)
		@Column(name = "Source", nullable = false)
		private AppEnums.TicketSource source;
		@Column(name = "RequesterId", nullable = false)
		private UUID requesterId;
		@Convert(converter = IntEnumConverter.RequesterRoleTierConv.class)
		@Column(name = "RequesterRoleTierAtCreation", nullable = false)
		private AppEnums.RequesterRoleTier requesterRoleTierAtCreation;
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
	}

	@Entity
	@Table(name = "TicketComments")
	@SQLRestriction("\"IsDeleted\" = false")
	@Getter
	@Setter
	public static class TicketComment extends AuditableEntity {
		@Column(name = "TicketId", nullable = false)
		private UUID ticketId;
		@Convert(converter = IntEnumConverter.CommentTypeConv.class)
		@Column(name = "CommentType", nullable = false)
		private AppEnums.CommentType commentType;
		@Column(name = "Body", nullable = false)
		private String body;
		@Column(name = "IsFromRequester", nullable = false)
		private boolean isFromRequester;
		@Column(name = "AuthorUserId", nullable = false)
		private UUID authorUserId;
		@ManyToOne(fetch = FetchType.LAZY)
		@JoinColumn(name = "TicketId", insertable = false, updatable = false)
		private Ticket ticket;
		@ManyToOne(fetch = FetchType.LAZY)
		@JoinColumn(name = "AuthorUserId", insertable = false, updatable = false)
		private User author;
	}

	@Entity
	@Table(name = "TicketHistory")
	@SQLRestriction("\"IsDeleted\" = false")
	@Getter
	@Setter
	public static class TicketHistory extends AuditableEntity {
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
	}

	@Entity
	@Table(name = "TicketAttachments")
	@SQLRestriction("\"IsDeleted\" = false")
	@Getter
	@Setter
	public static class TicketAttachment extends AuditableEntity {
		@Column(name = "TicketId", nullable = false)
		private UUID ticketId;
		@Column(name = "FileName", nullable = false)
		private String fileName;
		@Column(name = "ContentType", nullable = false)
		private String contentType;
		@Column(name = "FileSizeBytes", nullable = false)
		private long fileSizeBytes;
		@Column(name = "StorageProvider", nullable = false)
		private String storageProvider = "Stub";
		@Column(name = "StoragePath", nullable = false)
		private String storagePath;
		@Column(name = "UploadedByUserId", nullable = false)
		private UUID uploadedByUserId;
		@ManyToOne(fetch = FetchType.LAZY)
		@JoinColumn(name = "TicketId", insertable = false, updatable = false)
		private Ticket ticket;
	}

	@Entity
	@Table(name = "TicketFollowers")
	@SQLRestriction("\"IsDeleted\" = false")
	@Getter
	@Setter
	public static class TicketFollower extends AuditableEntity {
		@Column(name = "TicketId", nullable = false)
		private UUID ticketId;
		@Column(name = "UserId", nullable = false)
		private UUID userId;
		@ManyToOne(fetch = FetchType.LAZY)
		@JoinColumn(name = "TicketId", insertable = false, updatable = false)
		private Ticket ticket;
		@ManyToOne(fetch = FetchType.LAZY)
		@JoinColumn(name = "UserId", insertable = false, updatable = false)
		private User user;
	}

	@Entity
	@Table(name = "Incidents")
	@SQLRestriction("\"IsDeleted\" = false")
	@Getter
	@Setter
	public static class Incident extends AuditableEntity {
		@Column(name = "IncidentNumber", nullable = false, length = 50)
		private String incidentNumber;
		@Column(name = "Title", nullable = false, length = 500)
		private String title;
		@Column(name = "Description", nullable = false)
		private String description;
		@Convert(converter = IntEnumConverter.IncidentStatusConv.class)
		@Column(name = "Status", nullable = false)
		private AppEnums.IncidentStatus status = AppEnums.IncidentStatus.New;
		@Convert(converter = IntEnumConverter.IncidentSeverityConv.class)
		@Column(name = "Severity", nullable = false)
		private AppEnums.IncidentSeverity severity;
		@Convert(converter = IntEnumConverter.TicketVisibilityConv.class)
		@Column(name = "Visibility", nullable = false)
		private AppEnums.TicketVisibility visibility = AppEnums.TicketVisibility.Public;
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

	@Entity
	@Table(name = "IncidentUpdates")
	@SQLRestriction("\"IsDeleted\" = false")
	@Getter
	@Setter
	public static class IncidentUpdate extends AuditableEntity {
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
		private AppEnums.IncidentStatus statusChange;
		@ManyToOne(fetch = FetchType.LAZY)
		@JoinColumn(name = "IncidentId", insertable = false, updatable = false)
		private Incident incident;
	}

	@Entity
	@Table(name = "IncidentSubscribers")
	@SQLRestriction("\"IsDeleted\" = false")
	@Getter
	@Setter
	public static class IncidentSubscriber extends AuditableEntity {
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

	@Entity
	@Table(name = "TicketIncidentLinks")
	@SQLRestriction("\"IsDeleted\" = false")
	@Getter
	@Setter
	public static class TicketIncidentLink extends AuditableEntity {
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

	@Entity
	@Table(name = "SlaPolicies")
	@SQLRestriction("\"IsDeleted\" = false")
	@Getter
	@Setter
	public static class SlaPolicy extends AuditableEntity {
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

	@Entity
	@Table(name = "SlaPolicyTiers")
	@SQLRestriction("\"IsDeleted\" = false")
	@Getter
	@Setter
	public static class SlaPolicyTier extends AuditableEntity {
		@Column(name = "SlaPolicyId", nullable = false)
		private UUID slaPolicyId;
		@Convert(converter = IntEnumConverter.RequesterRoleTierConv.class)
		@Column(name = "RequesterRoleTier", nullable = false)
		private AppEnums.RequesterRoleTier requesterRoleTier;
		@Convert(converter = IntEnumConverter.TicketPriorityConv.class)
		@Column(name = "Priority", nullable = false)
		private AppEnums.TicketPriority priority;
		@Column(name = "FirstResponseMinutes", nullable = false)
		private int firstResponseMinutes;
		@Column(name = "ResolutionMinutes", nullable = false)
		private int resolutionMinutes;
		@ManyToOne(fetch = FetchType.LAZY)
		@JoinColumn(name = "SlaPolicyId", insertable = false, updatable = false)
		private SlaPolicy policy;
	}

	@Entity
	@Table(name = "TicketSlaClocks")
	@SQLRestriction("\"IsDeleted\" = false")
	@Getter
	@Setter
	public static class TicketSlaClock extends AuditableEntity {
		@Column(name = "TicketId", nullable = false)
		private UUID ticketId;
		@Column(name = "SlaPolicyId", nullable = false)
		private UUID slaPolicyId;
		@Column(name = "SlaPolicyTierId", nullable = false)
		private UUID slaPolicyTierId;
		@Convert(converter = IntEnumConverter.SlaMetricTypeConv.class)
		@Column(name = "MetricType", nullable = false)
		private AppEnums.SlaMetricType metricType;
		@Convert(converter = IntEnumConverter.SlaClockStatusConv.class)
		@Column(name = "Status", nullable = false)
		private AppEnums.SlaClockStatus status = AppEnums.SlaClockStatus.Running;
		@Column(name = "StartedAt", nullable = false)
		private Instant startedAt;
		@Column(name = "DueAt", nullable = false)
		private Instant dueAt;
		@Column(name = "PausedAt")
		private Instant pausedAt;
		@Column(name = "CompletedAt")
		private Instant completedAt;
		@Column(name = "TotalPausedMinutes", nullable = false)
		private int totalPausedMinutes;
		@Column(name = "IsBreached", nullable = false)
		private boolean isBreached;
		@Column(name = "WarningSent", nullable = false)
		private boolean warningSent;
	}

	@Entity
	@Table(name = "SlaEvents")
	@SQLRestriction("\"IsDeleted\" = false")
	@Getter
	@Setter
	public static class SlaEvent extends AuditableEntity {
		@Column(name = "TicketSlaClockId", nullable = false)
		private UUID ticketSlaClockId;
		@Convert(converter = IntEnumConverter.SlaEventTypeConv.class)
		@Column(name = "EventType", nullable = false)
		private AppEnums.SlaEventType eventType;
		@Column(name = "OccurredAt", nullable = false)
		private Instant occurredAt;
		@Column(name = "Details")
		private String details;
	}

	@Entity
	@Table(name = "InAppNotifications")
	@SQLRestriction("\"IsDeleted\" = false")
	@Getter
	@Setter
	public static class InAppNotification extends AuditableEntity {
		@Column(name = "UserId", nullable = false)
		private UUID userId;
		@Column(name = "Title", nullable = false)
		private String title;
		@Column(name = "Body", nullable = false)
		private String body;
		@Column(name = "EntityType")
		private String entityType;
		@Column(name = "EntityId")
		private UUID entityId;
		@Convert(converter = IntEnumConverter.NotificationChannelConv.class)
		@Column(name = "Channel", nullable = false)
		private AppEnums.NotificationChannel channel = AppEnums.NotificationChannel.InApp;
		@Column(name = "IsRead", nullable = false)
		private boolean isRead;
		@Column(name = "ReadAt")
		private Instant readAt;
	}

	@Entity
	@Table(name = "PlatformFeedback")
	@SQLRestriction("\"IsDeleted\" = false")
	@Getter
	@Setter
	public static class PlatformFeedback extends AuditableEntity {
		@Column(name = "SubmittedByUserId", nullable = false)
		private UUID submittedByUserId;
		@Convert(converter = IntEnumConverter.FeedbackCategoryConv.class)
		@Column(name = "Category", nullable = false)
		private AppEnums.FeedbackCategory category = AppEnums.FeedbackCategory.General;
		@Column(name = "Rating")
		private Integer rating;
		@Column(name = "Message", nullable = false)
		private String message;
		@ManyToOne(fetch = FetchType.LAZY)
		@JoinColumn(name = "SubmittedByUserId", insertable = false, updatable = false)
		private User submittedBy;
	}
}
