package com.newmark.ehts.dto.common;

import com.newmark.ehts.domain.entity.AuditableEntity;

import java.time.Instant;
import java.util.UUID;

public record AuditMetadataDto(
		UUID organizationId,
		Instant createdAt,
		UUID createdBy,
		Instant modifiedAt,
		UUID modifiedBy,
		boolean isDeleted,
		Instant deletedAt,
		UUID deletedBy) {
	public static AuditMetadataDto from(AuditableEntity entity) {
		return new AuditMetadataDto(
				entity.getOrganizationId(),
				entity.getCreatedAt(),
				entity.getCreatedBy(),
				entity.getModifiedAt(),
				entity.getModifiedBy(),
				entity.isDeleted(),
				entity.getDeletedAt(),
				entity.getDeletedBy());
	}
}
