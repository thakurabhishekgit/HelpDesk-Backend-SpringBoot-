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
		for (Method m : entity.getClass().getMethods()) {
			String n = m.getName();
			if (m.getParameterCount() != 0 || n.equals("getClass") ||
					!(n.startsWith("get") || n.startsWith("is"))) continue;
			String key = n.startsWith("is")
					? "is" + n.substring(2)
					: Character.toLowerCase(n.charAt(3)) + n.substring(4);
			if (key.equals("rowVersion") || key.equals("isDeleted")) continue;
			try {
				Object v = m.invoke(entity);
				if (v == null) {
					out.put(key, null);
					continue;
				}
				// Skip uninitialized lazy associations (no open session outside @Transactional)
				if (!Hibernate.isInitialized(v)) continue;
				if (v instanceof AppEnums.IntEnum e) v = DtoModels.EnumDetailDto.of(e);
				else if (v instanceof Entities.User u) v = new DtoModels.UserRefDto(u.getId(), u.getEmail(), u.getDisplayName());
				else if (v instanceof Entities.Department d) v = new DtoModels.DeptRefDto(d.getId(), d.getName(), DtoModels.EnumDetailDto.of(d.getCode()));
				else if (v instanceof Entities.Category c) v = new DtoModels.CategoryRefDto(c.getId(), c.getName());
				else if (v instanceof Entities.SubCategory s) v = new DtoModels.SubCategoryRefDto(s.getId(), s.getName());
				else if (v instanceof AuditableEntity || v instanceof Iterable<?> || v instanceof byte[]) continue;
				out.put(key, v);
			} catch (ReflectiveOperationException | RuntimeException ignored) {
				// Lazy load / proxy access failures are skipped; scalar fields still serialize.
			}
		}
		if (entity instanceof AuditableEntity a) out.put("audit", DtoModels.AuditMetadataDto.of(a));
		return out;
	}
}
