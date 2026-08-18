package com.newmark.ehts.service;

import com.newmark.ehts.domain.enums.CommentType;
import com.newmark.ehts.domain.enums.DepartmentCode;
import com.newmark.ehts.domain.enums.FeedbackCategory;
import com.newmark.ehts.domain.enums.IncidentSeverity;
import com.newmark.ehts.domain.enums.IncidentStatus;
import com.newmark.ehts.domain.enums.IntEnum;
import com.newmark.ehts.domain.enums.NotificationChannel;
import com.newmark.ehts.domain.enums.RequesterRoleTier;
import com.newmark.ehts.domain.enums.SlaClockStatus;
import com.newmark.ehts.domain.enums.SlaEventType;
import com.newmark.ehts.domain.enums.SlaMetricType;
import com.newmark.ehts.domain.enums.TicketPriority;
import com.newmark.ehts.domain.enums.TicketSource;
import com.newmark.ehts.domain.enums.TicketStatus;
import com.newmark.ehts.domain.enums.TicketVisibility;
import com.newmark.ehts.domain.enums.UserRole;
import com.newmark.ehts.dto.common.EnumDetailDto;
import com.newmark.ehts.dto.metadata.MetadataEnumsDto;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class MetadataService {
	public MetadataEnumsDto enums() {
		Map<String, List<EnumDetailDto>> enums = new LinkedHashMap<>();
		add(enums, "userRole", UserRole.values());
		add(enums, "requesterRoleTier", RequesterRoleTier.values());
		add(enums, "departmentCode", DepartmentCode.values());
		add(enums, "ticketStatus", TicketStatus.values());
		add(enums, "ticketPriority", TicketPriority.values());
		add(enums, "ticketVisibility", TicketVisibility.values());
		add(enums, "ticketSource", TicketSource.values());
		add(enums, "commentType", CommentType.values());
		add(enums, "slaMetricType", SlaMetricType.values());
		add(enums, "slaClockStatus", SlaClockStatus.values());
		add(enums, "slaEventType", SlaEventType.values());
		add(enums, "notificationChannel", NotificationChannel.values());
		add(enums, "incidentStatus", IncidentStatus.values());
		add(enums, "incidentSeverity", IncidentSeverity.values());
		add(enums, "feedbackCategory", FeedbackCategory.values());
		return new MetadataEnumsDto(enums);
	}

	private static void add(Map<String, List<EnumDetailDto>> out, String name, IntEnum[] values) {
		out.put(name, Arrays.stream(values).map(EnumDetailDto::of).toList());
	}
}
