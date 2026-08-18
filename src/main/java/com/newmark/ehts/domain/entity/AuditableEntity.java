package com.newmark.ehts.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@MappedSuperclass
@Getter
@Setter
public abstract class AuditableEntity {

	@Id
	@Column(name = "Id", nullable = false)
	private UUID id = UUID.randomUUID();

	@Column(name = "OrganizationId", nullable = false)
	private UUID organizationId;

	@Column(name = "CreatedAt", nullable = false)
	private Instant createdAt = Instant.now();

	@Column(name = "CreatedBy", nullable = false)
	private UUID createdBy = UUID.fromString("00000000-0000-0000-0000-000000000000");

	@Column(name = "ModifiedAt")
	private Instant modifiedAt;

	@Column(name = "ModifiedBy")
	private UUID modifiedBy;

	@Column(name = "IsDeleted", nullable = false)
	private boolean isDeleted;

	@Column(name = "DeletedAt")
	private Instant deletedAt;

	@Column(name = "DeletedBy")
	private UUID deletedBy;

	@Column(name = "RowVersion", insertable = false, updatable = false)
	private byte[] rowVersion;

	public void touch(UUID actorId) {
		this.modifiedAt = Instant.now();
		this.modifiedBy = actorId;
	}

	public void softDelete(UUID actorId) {
		this.isDeleted = true;
		this.deletedAt = Instant.now();
		this.deletedBy = actorId;
		touch(actorId);
	}
}
