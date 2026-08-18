package com.newmark.ehts.dto.ticket;

import java.util.UUID;

public record DepartmentQueueCountDto(UUID departmentId, String departmentName, int openCount, int unassignedCount) {}
