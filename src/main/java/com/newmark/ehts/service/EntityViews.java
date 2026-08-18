package com.newmark.ehts.service;

import com.newmark.ehts.domain.entity.AuditableEntity;
import com.newmark.ehts.domain.entity.Entities;
import com.newmark.ehts.domain.enums.AppEnums;
import com.newmark.ehts.dto.common.DtoModels;
import org.hibernate.Hibernate;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

final class EntityViews {
	private EntityViews() {}

	static Map<String, Object> of(Object entity) {
		Map<String, Object> out = new LinkedHashMap<>();
		for (Method method : entity.getClass().getMethods()) {
			String name = method.getName();
			if (method.getParameterCount() != 0
					|| name.equals("getClass")
					|| !(name.startsWith("get") || name.startsWith("is"))) {
				continue;
			}
			String key = name.startsWith("is")
					? "is" + name.substring(2)
					: Character.toLowerCase(name.charAt(3)) + name.substring(4);
			if (key.equals("rowVersion") || key.equals("isDeleted")) {
				continue;
			}
			try {
				Object value = method.invoke(entity);
				if (value == null) {
					out.put(key, null);
					continue;
				}
				// Skip uninitialized lazy associations (no open session outside @Transactional)
				if (!Hibernate.isInitialized(value)) {
					continue;
				}
				if (value instanceof AppEnums.IntEnum enumValue) {
					value = DtoModels.EnumDetailDto.of(enumValue);
				} else if (value instanceof Entities.User user) {
					value = new DtoModels.UserRefDto(user.getId(), user.getEmail(), user.getDisplayName());
				} else if (value instanceof Entities.Department department) {
					value = new DtoModels.DeptRefDto(
							department.getId(),
							department.getName(),
							DtoModels.EnumDetailDto.of(department.getCode()));
				} else if (value instanceof Entities.Category category) {
					value = new DtoModels.CategoryRefDto(category.getId(), category.getName());
				} else if (value instanceof Entities.SubCategory subCategory) {
					value = new DtoModels.SubCategoryRefDto(subCategory.getId(), subCategory.getName());
				} else if (value instanceof AuditableEntity
						|| value instanceof Iterable<?>
						|| value instanceof byte[]) {
					continue;
				}
				out.put(key, value);
			} catch (ReflectiveOperationException | RuntimeException ignored) {
				// Lazy load / proxy access failures are skipped; scalar fields still serialize.
			}
		}
		if (entity instanceof AuditableEntity auditable) {
			out.put("audit", DtoModels.AuditMetadataDto.of(auditable));
		}
		return out;
	}
}
