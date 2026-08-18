package com.newmark.ehts.service;

import com.newmark.ehts.domain.entity.SlaEvent;
import com.newmark.ehts.domain.entity.SlaPolicy;
import com.newmark.ehts.domain.entity.SlaPolicyTier;
import com.newmark.ehts.domain.entity.TicketSlaClock;
import com.newmark.ehts.dto.common.PagedResultDto;
import com.newmark.ehts.dto.sla.CreateSlaPolicyRequest;
import com.newmark.ehts.dto.sla.SlaEventDetailDto;
import com.newmark.ehts.dto.sla.SlaPolicyDetailDto;
import com.newmark.ehts.dto.sla.SlaPolicySummaryDetailDto;
import com.newmark.ehts.dto.sla.SlaPolicyTierItemRequest;
import com.newmark.ehts.dto.sla.SetSlaPolicyTiersRequest;
import com.newmark.ehts.dto.sla.TicketSlaClockDetailDto;
import com.newmark.ehts.dto.sla.TicketSlaDetailDto;
import com.newmark.ehts.dto.sla.UpdateSlaPolicyRequest;
import com.newmark.ehts.mapper.SlaMapper;
import com.newmark.ehts.repository.SlaEventRepository;
import com.newmark.ehts.repository.SlaPolicyRepository;
import com.newmark.ehts.repository.SlaPolicyTierRepository;
import com.newmark.ehts.repository.TicketSlaClockRepository;
import com.newmark.ehts.repository.UserRepository;
import com.newmark.ehts.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class SlaService {
	private final SlaPolicyRepository policies;
	private final SlaPolicyTierRepository tiers;
	private final TicketSlaClockRepository clocks;
	private final SlaEventRepository events;
	private final UserRepository users;
	private final CurrentUser current;
	private final SlaMapper mapper;

	public SlaService(
			SlaPolicyRepository policies,
			SlaPolicyTierRepository tiers,
			TicketSlaClockRepository clocks,
			SlaEventRepository events,
			UserRepository users,
			CurrentUser current,
			SlaMapper mapper) {
		this.policies = policies;
		this.tiers = tiers;
		this.clocks = clocks;
		this.events = events;
		this.users = users;
		this.current = current;
		this.mapper = mapper;
	}

	public PagedResultDto<SlaPolicySummaryDetailDto> policies(int skip, int take, Boolean active) {
		var items = policies.findAll().stream()
				.filter(policy -> active == null || policy.isActive() == active)
				.map(policy -> mapper.toSummary(policy, tiers.findBySlaPolicyId(policy.getId()).size()))
				.toList();
		return PagedResultDto.slice(items, skip, take);
	}

	public SlaPolicyDetailDto policy(UUID id) {
		return mapper.toDetail(
				policies.findById(id).orElseThrow(() -> new NoSuchElementException("SLA policy not found.")),
				tiers.findBySlaPolicyId(id));
	}

	@Transactional
	public SlaPolicyDetailDto create(CreateSlaPolicyRequest request) {
		UUID actor = current.id();
		UUID org = users.findById(actor).orElseThrow().getOrganizationId();
		var policy = new SlaPolicy();
		policy.setOrganizationId(org);
		policy.setName(request.name());
		policy.setDescription(request.description());
		policy.setDefault(request.isDefault());
		policy.setActive(request.isActive());
		policy.setWarningThresholdPercent(request.warningThresholdPercent() == 0 ? 80 : request.warningThresholdPercent());
		policy.setCreatedBy(actor);
		policies.save(policy);
		setTiers(policy, request.tiers(), actor);
		return policy(policy.getId());
	}

	@Transactional
	public SlaPolicyDetailDto update(UUID id, UpdateSlaPolicyRequest request) {
		var policy = policies.findById(id).orElseThrow();
		policy.setName(request.name());
		policy.setDescription(request.description());
		policy.setDefault(request.isDefault());
		policy.setActive(request.isActive());
		policy.setWarningThresholdPercent(request.warningThresholdPercent());
		policy.touch(current.id());
		policies.save(policy);
		return policy(id);
	}

	@Transactional
	public SlaPolicyDetailDto setTiers(UUID id, SetSlaPolicyTiersRequest request) {
		var policy = policies.findById(id).orElseThrow();
		setTiers(policy, request.tiers(), current.id());
		return policy(id);
	}

	public TicketSlaDetailDto ticket(UUID ticketId) {
		List<TicketSlaClock> ticketClocks = clocks.findByTicketId(ticketId);
		if (ticketClocks.isEmpty()) {
			throw new NoSuchElementException("SLA clocks not found.");
		}
		SlaPolicy policy = policies.findById(ticketClocks.getFirst().getSlaPolicyId()).orElse(null);
		int warning = policy == null ? 80 : policy.getWarningThresholdPercent();
		List<TicketSlaClockDetailDto> clockDtos = ticketClocks.stream().map(c -> mapper.toClock(c, warning)).toList();
		return mapper.toTicketSla(ticketId, policy, clockDtos);
	}

	public List<SlaEventDetailDto> events(UUID ticketId) {
		List<UUID> clockIds = clocks.findByTicketId(ticketId).stream().map(TicketSlaClock::getId).toList();
		if (clockIds.isEmpty()) {
			return List.of();
		}
		return events.findByTicketSlaClockIdIn(clockIds).stream().map(mapper::toEvent).toList();
	}

	private void setTiers(SlaPolicy policy, List<SlaPolicyTierItemRequest> values, UUID actor) {
		tiers.findBySlaPolicyId(policy.getId()).forEach(tier -> {
			tier.softDelete(actor);
			tiers.save(tier);
		});
		for (var value : values == null ? List.<SlaPolicyTierItemRequest>of() : values) {
			var tier = new SlaPolicyTier();
			tier.setOrganizationId(policy.getOrganizationId());
			tier.setSlaPolicyId(policy.getId());
			tier.setRequesterRoleTier(value.requesterRoleTier());
			tier.setPriority(value.priority());
			tier.setFirstResponseMinutes(value.firstResponseMinutes());
			tier.setResolutionMinutes(value.resolutionMinutes());
			tier.setCreatedBy(actor);
			tiers.save(tier);
		}
	}
}
