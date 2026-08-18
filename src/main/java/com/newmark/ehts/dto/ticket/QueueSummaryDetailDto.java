package com.newmark.ehts.dto.ticket;

import java.util.List;

public record QueueSummaryDetailDto(
		int unassignedCount,
		int myQueueCount,
		int openCount,
		int overdueCount,
		int slaBreachCount,
		int slaWarningCount,
		List<DepartmentQueueCountDto> byDepartment) {}
