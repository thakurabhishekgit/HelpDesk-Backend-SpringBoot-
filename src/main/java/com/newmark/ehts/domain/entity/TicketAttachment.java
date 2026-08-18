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
@Table(name = "TicketAttachments")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class TicketAttachment extends AuditableEntity {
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

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "UploadedByUserId", insertable = false, updatable = false)
	private User uploadedBy;
}
