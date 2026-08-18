package com.newmark.ehts.mapper;

import com.newmark.ehts.domain.entity.SlaEvent;
import com.newmark.ehts.domain.entity.SlaPolicy;
import com.newmark.ehts.domain.entity.SlaPolicyTier;
import com.newmark.ehts.domain.entity.TicketSlaClock;
import com.newmark.ehts.dto.common.AuditMetadataDto;
import com.newmark.ehts.dto.common.EnumDetailDto;
import com.newmark.ehts.dto.sla.SlaEventDetailDto;
import com.newmark.ehts.dto.sla.SlaPolicyDetailDto;
import com.newmark.ehts.dto.sla.SlaPolicySummaryDetailDto;
import com.newmark.ehts.dto.sla.SlaPolicyTierDetailDto;
import com.newmark.ehts.dto.sla.TicketSlaClockDetailDto;
import com.newmark.ehts.dto.sla.TicketSlaDetailDto;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SlaMapper {
	public SlaPolicySummaryDetailDto toSummary(SlaPolicy policy, int tierCount) {
		return new SlaPolicySummaryDetailDto(
				policy.getId(),
				policy.getName(),
				policy.isDefault(),
				policy.isActive(),
				tierCount,
				AuditMetadataDto.from(policy));
	}

	public SlaPolicyDetailDto toDetail(SlaPolicy policy, List<SlaPolicyTier> tiers) {
		return new SlaPolicyDetailDto(
				policy.getId(),
				policy.getName(),
				policy.getDescription(),
				policy.isDefault(),
				policy.isActive(),
				policy.getWarningThresholdPercent(),
				tiers.stream().map(this::toTier).toList(),
				AuditMetadataDto.from(policy));
	}

	public SlaPolicyTierDetailDto toTier(SlaPolicyTier tier) {
		return new SlaPolicyTierDetailDto(
				tier.getId(),
				EnumDetailDto.of(tier.getRequesterRoleTier()),
				EnumDetailDto.of(tier.getPriority()),
				tier.getFirstResponseMinutes(),
				tier.getResolutionMinutes());
	}

	public TicketSlaClockDetailDto toClock(TicketSlaClock clock, int warningPercent) {
		int percent = clock.percentElapsed();
		return new TicketSlaClockDetailDto(
				clock.getId(),
				EnumDetailDto.of(clock.getMetricType()),
				EnumDetailDto.of(clock.getStatus()),
				clock.getStartedAt(),
				clock.getDueAt(),
				clock.getPausedAt(),
				clock.getCompletedAt(),
				clock.getTotalPausedMinutes(),
				clock.isBreached(),
				clock.elapsedMinutes(),
				clock.remainingMinutes(),
				percent,
				percent >= warningPercent && !clock.isBreached());
	}

	public TicketSlaDetailDto toTicketSla(java.util.UUID ticketId, SlaPolicy policy, List<TicketSlaClockDetailDto> clocks) {
		return new TicketSlaDetailDto(
				ticketId,
				policy == null ? null : policy.getId(),
				policy == null ? null : policy.getName(),
				clocks);
	}

	public SlaEventDetailDto toEvent(SlaEvent event) {
		return new SlaEventDetailDto(
				event.getId(), EnumDetailDto.of(event.getEventType()), event.getOccurredAt(), event.getDetails());
	}
}
