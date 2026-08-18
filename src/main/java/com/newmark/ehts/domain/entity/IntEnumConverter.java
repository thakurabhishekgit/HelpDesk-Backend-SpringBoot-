package com.newmark.ehts.domain.entity;

import com.newmark.ehts.domain.enums.AppEnums;
import com.newmark.ehts.domain.enums.AppEnums.IntEnum;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

public final class IntEnumConverter {
	private IntEnumConverter() {}

	public static abstract class Base<E extends Enum<E> & IntEnum> implements AttributeConverter<E, Integer> {
		private final Class<E> type;

		protected Base(Class<E> type) {
			this.type = type;
		}

		@Override
		public Integer convertToDatabaseColumn(E attribute) {
			return attribute == null ? null : attribute.getValue();
		}

		@Override
		public E convertToEntityAttribute(Integer dbData) {
			return AppEnums.fromValue(type, dbData);
		}
	}

	@Converter(autoApply = false)
	public static class UserRoleConv extends Base<AppEnums.UserRole> {
		public UserRoleConv() {
			super(AppEnums.UserRole.class);
		}
	}

	@Converter(autoApply = false)
	public static class RequesterRoleTierConv extends Base<AppEnums.RequesterRoleTier> {
		public RequesterRoleTierConv() {
			super(AppEnums.RequesterRoleTier.class);
		}
	}

	@Converter(autoApply = false)
	public static class DepartmentCodeConv extends Base<AppEnums.DepartmentCode> {
		public DepartmentCodeConv() {
			super(AppEnums.DepartmentCode.class);
		}
	}

	@Converter(autoApply = false)
	public static class TicketStatusConv extends Base<AppEnums.TicketStatus> {
		public TicketStatusConv() {
			super(AppEnums.TicketStatus.class);
		}
	}

	@Converter(autoApply = false)
	public static class TicketPriorityConv extends Base<AppEnums.TicketPriority> {
		public TicketPriorityConv() {
			super(AppEnums.TicketPriority.class);
		}
	}

	@Converter(autoApply = false)
	public static class TicketVisibilityConv extends Base<AppEnums.TicketVisibility> {
		public TicketVisibilityConv() {
			super(AppEnums.TicketVisibility.class);
		}
	}

	@Converter(autoApply = false)
	public static class TicketSourceConv extends Base<AppEnums.TicketSource> {
		public TicketSourceConv() {
			super(AppEnums.TicketSource.class);
		}
	}

	@Converter(autoApply = false)
	public static class CommentTypeConv extends Base<AppEnums.CommentType> {
		public CommentTypeConv() {
			super(AppEnums.CommentType.class);
		}
	}

	@Converter(autoApply = false)
	public static class IncidentStatusConv extends Base<AppEnums.IncidentStatus> {
		public IncidentStatusConv() {
			super(AppEnums.IncidentStatus.class);
		}
	}

	@Converter(autoApply = false)
	public static class IncidentSeverityConv extends Base<AppEnums.IncidentSeverity> {
		public IncidentSeverityConv() {
			super(AppEnums.IncidentSeverity.class);
		}
	}

	@Converter(autoApply = false)
	public static class SlaMetricTypeConv extends Base<AppEnums.SlaMetricType> {
		public SlaMetricTypeConv() {
			super(AppEnums.SlaMetricType.class);
		}
	}

	@Converter(autoApply = false)
	public static class SlaClockStatusConv extends Base<AppEnums.SlaClockStatus> {
		public SlaClockStatusConv() {
			super(AppEnums.SlaClockStatus.class);
		}
	}

	@Converter(autoApply = false)
	public static class SlaEventTypeConv extends Base<AppEnums.SlaEventType> {
		public SlaEventTypeConv() {
			super(AppEnums.SlaEventType.class);
		}
	}

	@Converter(autoApply = false)
	public static class NotificationChannelConv extends Base<AppEnums.NotificationChannel> {
		public NotificationChannelConv() {
			super(AppEnums.NotificationChannel.class);
		}
	}

	@Converter(autoApply = false)
	public static class FeedbackCategoryConv extends Base<AppEnums.FeedbackCategory> {
		public FeedbackCategoryConv() {
			super(AppEnums.FeedbackCategory.class);
		}
	}
}
