package com.newmark.ehts.service;

import com.newmark.ehts.domain.entity.Entities;
import com.newmark.ehts.domain.enums.AppEnums;
import com.newmark.ehts.dto.common.DtoModels;
import com.newmark.ehts.repository.SlaEventRepository;
import com.newmark.ehts.repository.SlaPolicyRepository;
import com.newmark.ehts.repository.SlaPolicyTierRepository;
import com.newmark.ehts.repository.TicketSlaClockRepository;
import com.newmark.ehts.repository.UserRepository;
import com.newmark.ehts.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SlaService {
	private final SlaPolicyRepository policies;
	private final SlaPolicyTierRepository tiers;
	private final TicketSlaClockRepository clocks;
	private final SlaEventRepository events;
	private final UserRepository users;
	private final CurrentUser current;

	public SlaService(
			SlaPolicyRepository policies,
			SlaPolicyTierRepository tiers,
			TicketSlaClockRepository clocks,
			SlaEventRepository events,
			UserRepository users,
			CurrentUser current) {
		this.policies = policies;
		this.tiers = tiers;
		this.clocks = clocks;
		this.events = events;
		this.users = users;
		this.current = current;
	}

	public DtoModels.PagedResultDto<Map<String, Object>> policies(int skip, int take, Boolean active) {
		return DtoModels.PagedResultDto.slice(
				policies.findAll().stream()
						.filter(policy -> active == null || policy.isActive() == active)
						.map(this::detail)
						.toList(),
				skip,
				take);
	}

	public Map<String, Object> policy(UUID id) {
		return detail(policies.findById(id).orElseThrow());
	}

	@Transactional
	public Map<String, Object> create(
			String name,
			String description,
			boolean isDefault,
			boolean active,
			int warning,
			List<TierInput> values) {
		UUID actor = current.id();
		UUID org = users.findById(actor).orElseThrow().getOrganizationId();
		var policy = new Entities.SlaPolicy();
		policy.setOrganizationId(org);
		policy.setName(name);
		policy.setDescription(description);
		policy.setDefault(isDefault);
		policy.setActive(active);
		policy.setWarningThresholdPercent(warning);
		policy.setCreatedBy(actor);
		policies.save(policy);
		setTiers(policy, values, actor);
		return detail(policy);
	}

	@Transactional
	public Map<String, Object> update(
			UUID id, String name, String description, boolean isDefault, boolean active, int warning) {
		var policy = policies.findById(id).orElseThrow();
		policy.setName(name);
		policy.setDescription(description);
		policy.setDefault(isDefault);
		policy.setActive(active);
		policy.setWarningThresholdPercent(warning);
		policy.touch(current.id());
		return detail(policies.save(policy));
	}

	@Transactional
	public Map<String, Object> setTiers(UUID id, List<TierInput> values) {
		var policy = policies.findById(id).orElseThrow();
		setTiers(policy, values, current.id());
		return detail(policy);
	}

	public Map<String, Object> ticket(UUID ticket) {
		var ticketClocks = clocks.findAll().stream()
				.filter(clock -> clock.getTicketId().equals(ticket))
				.map(EntityViews::of)
				.toList();
		if (ticketClocks.isEmpty()) {
			throw new NoSuchElementException("SLA clocks not found.");
		}
		return Map.of("ticketId", ticket, "clocks", ticketClocks);
	}

	public List<Map<String, Object>> events(UUID ticket) {
		Set<UUID> clockIds = clocks.findAll().stream()
				.filter(clock -> clock.getTicketId().equals(ticket))
				.map(Entities.TicketSlaClock::getId)
				.collect(Collectors.toSet());
		return events.findAll().stream()
				.filter(event -> clockIds.contains(event.getTicketSlaClockId()))
				.map(EntityViews::of)
				.toList();
	}

	private void setTiers(Entities.SlaPolicy policy, List<TierInput> values, UUID actor) {
		tiers.findAll().stream()
				.filter(tier -> tier.getSlaPolicyId().equals(policy.getId()))
				.forEach(tier -> {
					tier.softDelete(actor);
					tiers.save(tier);
				});
		for (var value : values == null ? List.<TierInput>of() : values) {
			var tier = new Entities.SlaPolicyTier();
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

	private Map<String, Object> detail(Entities.SlaPolicy policy) {
		var view = EntityViews.of(policy);
		view.put(
				"tiers",
				tiers.findAll().stream()
						.filter(tier -> tier.getSlaPolicyId().equals(policy.getId()))
						.map(EntityViews::of)
						.toList());
		return view;
	}

	public record TierInput(
			AppEnums.RequesterRoleTier requesterRoleTier,
			AppEnums.TicketPriority priority,
			int firstResponseMinutes,
			int resolutionMinutes) {}
}
