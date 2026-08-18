package com.newmark.ehts.domain.entity;

import com.newmark.ehts.domain.enums.EmailProcessingStatus;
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
@Table(name = "InboundEmailMessages")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class InboundEmailMessage extends AuditableEntity {
	@Column(name = "GraphMessageId", nullable = false, length = 200)
	private String graphMessageId;

	@Column(name = "InternetMessageId", length = 300)
	private String internetMessageId;

	@Column(name = "ConversationId", length = 200)
	private String conversationId;

	@Column(name = "FromAddress", nullable = false, length = 256)
	private String fromAddress;

	@Column(name = "FromDisplayName", length = 200)
	private String fromDisplayName;

	@Column(name = "Subject", nullable = false, length = 500)
	private String subject;

	@Column(name = "BodyText", nullable = false)
	private String bodyText;

	@Convert(converter = IntEnumConverter.EmailProcessingStatusConv.class)
	@Column(name = "ProcessingStatus", nullable = false)
	private EmailProcessingStatus processingStatus = EmailProcessingStatus.Pending;

	@Column(name = "MappedTicketId")
	private UUID mappedTicketId;

	@Column(name = "MappedUserId")
	private UUID mappedUserId;

	@Column(name = "ProcessingError")
	private String processingError;

	@Column(name = "ReceivedAt", nullable = false)
	private Instant receivedAt;

	@Column(name = "ProcessedAt")
	private Instant processedAt;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "MappedTicketId", insertable = false, updatable = false)
	private Ticket mappedTicket;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "MappedUserId", insertable = false, updatable = false)
	private User mappedUser;
}
