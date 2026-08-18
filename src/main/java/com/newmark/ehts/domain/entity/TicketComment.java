package com.newmark.ehts.domain.entity;

import com.newmark.ehts.domain.enums.CommentType;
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
@Table(name = "TicketComments")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class TicketComment extends AuditableEntity {
	@Column(name = "TicketId", nullable = false)
	private UUID ticketId;

	@Convert(converter = IntEnumConverter.CommentTypeConv.class)
	@Column(name = "CommentType", nullable = false)
	private CommentType commentType;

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
