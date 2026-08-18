package com.newmark.ehts.service;

import com.newmark.ehts.domain.enums.AppEnums;
import com.newmark.ehts.dto.common.DtoModels;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Mirrors .NET MetadataService / MetadataEnumsDto — SPA expects {@code { enums: { ticketStatus: [...] } }}.
 */
@Service
public class MetadataService {
	public Map<String, Object> enums() {
		Map<String, Object> enums = new LinkedHashMap<>();
		add(enums, "userRole", AppEnums.UserRole.values());
		add(enums, "requesterRoleTier", AppEnums.RequesterRoleTier.values());
		add(enums, "departmentCode", AppEnums.DepartmentCode.values());
		add(enums, "ticketStatus", AppEnums.TicketStatus.values());
		add(enums, "ticketPriority", AppEnums.TicketPriority.values());
		add(enums, "ticketVisibility", AppEnums.TicketVisibility.values());
		add(enums, "ticketSource", AppEnums.TicketSource.values());
		add(enums, "commentType", AppEnums.CommentType.values());
		add(enums, "slaMetricType", AppEnums.SlaMetricType.values());
		add(enums, "slaClockStatus", AppEnums.SlaClockStatus.values());
		add(enums, "slaEventType", AppEnums.SlaEventType.values());
		add(enums, "notificationChannel", AppEnums.NotificationChannel.values());
		add(enums, "incidentStatus", AppEnums.IncidentStatus.values());
		add(enums, "incidentSeverity", AppEnums.IncidentSeverity.values());
		add(enums, "feedbackCategory", AppEnums.FeedbackCategory.values());
		return Map.of("enums", enums);
	}

	private static void add(Map<String, Object> out, String name, AppEnums.IntEnum[] values) {
		out.put(name, Arrays.stream(values).map(DtoModels.EnumDetailDto::of).toList());
	}
}
