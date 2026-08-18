package com.newmark.ehts.domain.entity;

import com.newmark.ehts.domain.enums.TicketEmailKind;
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
@Table(name = "TicketEmailMessages")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class TicketEmailMessage extends AuditableEntity {
	@Column(name = "TicketId", nullable = false)
	private UUID ticketId;

	@Convert(converter = IntEnumConverter.TicketEmailKindConv.class)
	@Column(name = "Kind", nullable = false)
	private TicketEmailKind kind;

	@Column(name = "Subject", nullable = false)
	private String subject;

	@Column(name = "RecipientEmail", nullable = false)
	private String recipientEmail;

	@Column(name = "RecipientDisplayName")
	private String recipientDisplayName;

	@Column(name = "Summary")
	private String summary;

	@Column(name = "Succeeded", nullable = false)
	private boolean succeeded;

	@Column(name = "ErrorMessage")
	private String errorMessage;

	@Column(name = "GraphMessageId")
	private String graphMessageId;

	@Column(name = "OutlookWebLink")
	private String outlookWebLink;

	@Column(name = "TriggeredByUserId")
	private UUID triggeredByUserId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "TicketId", insertable = false, updatable = false)
	private Ticket ticket;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "TriggeredByUserId", insertable = false, updatable = false)
	private User triggeredBy;
}
