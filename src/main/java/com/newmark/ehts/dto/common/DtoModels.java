package com.newmark.ehts.dto.common;

import com.newmark.ehts.domain.entity.AuditableEntity;
import com.newmark.ehts.domain.enums.AppEnums;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class DtoModels {
	private DtoModels() {}

	public record EnumDetailDto(int value, String name) {
		public static EnumDetailDto of(AppEnums.IntEnum value) {
			return value == null ? null : new EnumDetailDto(value.getValue(), value.name());
		}
	}

	public record AuditMetadataDto(
			UUID organizationId,
			Instant createdAt,
			UUID createdBy,
			Instant modifiedAt,
			UUID modifiedBy,
			boolean isDeleted,
			Instant deletedAt,
			UUID deletedBy) {
		public static AuditMetadataDto of(AuditableEntity entity) {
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

	public record PagedResultDto<T>(
			List<T> items,
			long totalCount,
			int skip,
			int take,
			int page,
			int totalPages,
			boolean hasNextPage,
			boolean hasPreviousPage) {
		public static <T> PagedResultDto<T> of(List<T> items, long total, int skip, int take) {
			int page = take > 0 ? skip / take + 1 : 1;
			int pages = take > 0 ? (int) Math.ceil(total / (double) take) : 1;
			return new PagedResultDto<>(
					items, total, skip, take, page, pages, skip + take < total, skip > 0);
		}

		public static <T> PagedResultDto<T> slice(List<T> all, int skip, int take) {
			int from = Math.min(Math.max(skip, 0), all.size());
			int to = Math.min(from + Math.clamp(take, 1, 100), all.size());
			return of(all.subList(from, to), all.size(), skip, take);
		}
	}

	public record UserRefDto(UUID id, String email, String displayName) {}
	public record DeptRefDto(UUID id, String name, EnumDetailDto code) {}
	public record CategoryRefDto(UUID id, String name) {}
	public record SubCategoryRefDto(UUID id, String name) {}
	public record OrganizationRefDto(UUID id, String code, String name) {}
}
