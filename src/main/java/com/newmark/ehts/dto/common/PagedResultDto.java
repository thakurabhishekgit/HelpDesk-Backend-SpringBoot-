package com.newmark.ehts.dto.common;

import java.util.List;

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
		return new PagedResultDto<>(items, total, skip, take, page, pages, skip + take < total, skip > 0);
	}

	public static <T> PagedResultDto<T> slice(List<T> all, int skip, int take) {
		int from = Math.min(Math.max(skip, 0), all.size());
		int to = Math.min(from + Math.clamp(take, 1, 100), all.size());
		return of(all.subList(from, to), all.size(), skip, take);
	}
}
