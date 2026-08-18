package com.newmark.ehts.domain.entity;

import com.newmark.ehts.domain.enums.NotificationChannel;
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
@Table(name = "InAppNotifications")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class InAppNotification extends AuditableEntity {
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
	private NotificationChannel channel = NotificationChannel.InApp;

	@Column(name = "IsRead", nullable = false)
	private boolean isRead;

	@Column(name = "ReadAt")
	private Instant readAt;
}
