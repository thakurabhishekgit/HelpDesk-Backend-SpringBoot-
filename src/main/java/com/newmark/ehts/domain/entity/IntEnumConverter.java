package com.newmark.ehts.domain.entity;

import com.newmark.ehts.domain.enums.CommentType;
import com.newmark.ehts.domain.enums.DepartmentCode;
import com.newmark.ehts.domain.enums.EmailProcessingStatus;
import com.newmark.ehts.domain.enums.FeedbackCategory;
import com.newmark.ehts.domain.enums.IncidentSeverity;
import com.newmark.ehts.domain.enums.IncidentStatus;
import com.newmark.ehts.domain.enums.IntEnum;
import com.newmark.ehts.domain.enums.IntEnums;
import com.newmark.ehts.domain.enums.NotificationChannel;
import com.newmark.ehts.domain.enums.RequesterRoleTier;
import com.newmark.ehts.domain.enums.SlaClockStatus;
import com.newmark.ehts.domain.enums.SlaEventType;
import com.newmark.ehts.domain.enums.SlaMetricType;
import com.newmark.ehts.domain.enums.TicketEmailKind;
import com.newmark.ehts.domain.enums.TicketPriority;
import com.newmark.ehts.domain.enums.TicketSource;
import com.newmark.ehts.domain.enums.TicketStatus;
import com.newmark.ehts.domain.enums.TicketVisibility;
import com.newmark.ehts.domain.enums.UserRole;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

public final class IntEnumConverter {
	private IntEnumConverter() {}

	public abstract static class Base<E extends Enum<E> & IntEnum> implements AttributeConverter<E, Integer> {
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
			return IntEnums.fromValue(type, dbData);
		}
	}

	@Converter(autoApply = false)
	public static class UserRoleConv extends Base<UserRole> {
		public UserRoleConv() {
			super(UserRole.class);
		}
	}

	@Converter(autoApply = false)
	public static class RequesterRoleTierConv extends Base<RequesterRoleTier> {
		public RequesterRoleTierConv() {
			super(RequesterRoleTier.class);
		}
	}

	@Converter(autoApply = false)
	public static class DepartmentCodeConv extends Base<DepartmentCode> {
		public DepartmentCodeConv() {
			super(DepartmentCode.class);
		}
	}

	@Converter(autoApply = false)
	public static class TicketStatusConv extends Base<TicketStatus> {
		public TicketStatusConv() {
			super(TicketStatus.class);
		}
	}

	@Converter(autoApply = false)
	public static class TicketPriorityConv extends Base<TicketPriority> {
		public TicketPriorityConv() {
			super(TicketPriority.class);
		}
	}

	@Converter(autoApply = false)
	public static class TicketVisibilityConv extends Base<TicketVisibility> {
		public TicketVisibilityConv() {
			super(TicketVisibility.class);
		}
	}

	@Converter(autoApply = false)
	public static class TicketSourceConv extends Base<TicketSource> {
		public TicketSourceConv() {
			super(TicketSource.class);
		}
	}

	@Converter(autoApply = false)
	public static class CommentTypeConv extends Base<CommentType> {
		public CommentTypeConv() {
			super(CommentType.class);
		}
	}

	@Converter(autoApply = false)
	public static class IncidentStatusConv extends Base<IncidentStatus> {
		public IncidentStatusConv() {
			super(IncidentStatus.class);
		}
	}

	@Converter(autoApply = false)
	public static class IncidentSeverityConv extends Base<IncidentSeverity> {
		public IncidentSeverityConv() {
			super(IncidentSeverity.class);
		}
	}

	@Converter(autoApply = false)
	public static class SlaMetricTypeConv extends Base<SlaMetricType> {
		public SlaMetricTypeConv() {
			super(SlaMetricType.class);
		}
	}

	@Converter(autoApply = false)
	public static class SlaClockStatusConv extends Base<SlaClockStatus> {
		public SlaClockStatusConv() {
			super(SlaClockStatus.class);
		}
	}

	@Converter(autoApply = false)
	public static class SlaEventTypeConv extends Base<SlaEventType> {
		public SlaEventTypeConv() {
			super(SlaEventType.class);
		}
	}

	@Converter(autoApply = false)
	public static class NotificationChannelConv extends Base<NotificationChannel> {
		public NotificationChannelConv() {
			super(NotificationChannel.class);
		}
	}

	@Converter(autoApply = false)
	public static class FeedbackCategoryConv extends Base<FeedbackCategory> {
		public FeedbackCategoryConv() {
			super(FeedbackCategory.class);
		}
	}

	@Converter(autoApply = false)
	public static class TicketEmailKindConv extends Base<TicketEmailKind> {
		public TicketEmailKindConv() {
			super(TicketEmailKind.class);
		}
	}

	@Converter(autoApply = false)
	public static class EmailProcessingStatusConv extends Base<EmailProcessingStatus> {
		public EmailProcessingStatusConv() {
			super(EmailProcessingStatus.class);
		}
	}
}
