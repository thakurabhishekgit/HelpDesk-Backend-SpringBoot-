package com.newmark.ehts.domain.entity;

import com.newmark.ehts.domain.enums.SlaClockStatus;
import com.newmark.ehts.domain.enums.SlaMetricType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "TicketSlaClocks")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class TicketSlaClock extends AuditableEntity {
	@Column(name = "TicketId", nullable = false)
	private UUID ticketId;

	@Column(name = "SlaPolicyId", nullable = false)
	private UUID slaPolicyId;

	@Column(name = "SlaPolicyTierId", nullable = false)
	private UUID slaPolicyTierId;

	@Convert(converter = IntEnumConverter.SlaMetricTypeConv.class)
	@Column(name = "MetricType", nullable = false)
	private SlaMetricType metricType;

	@Convert(converter = IntEnumConverter.SlaClockStatusConv.class)
	@Column(name = "Status", nullable = false)
	private SlaClockStatus status = SlaClockStatus.Running;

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

	public int elapsedMinutes() {
		Instant end = completedAt != null ? completedAt : Instant.now();
		long total = Duration.between(startedAt, end).toMinutes() - totalPausedMinutes;
		return (int) Math.max(0, total);
	}

	public int remainingMinutes() {
		if (completedAt != null) {
			return 0;
		}
		return (int) Math.max(0, Duration.between(Instant.now(), dueAt).toMinutes());
	}

	public int percentElapsed() {
		long window = Duration.between(startedAt, dueAt).toMinutes();
		if (window <= 0) {
			return 100;
		}
		return (int) Math.min(100, Math.round(elapsedMinutes() * 100.0 / window));
	}
}
