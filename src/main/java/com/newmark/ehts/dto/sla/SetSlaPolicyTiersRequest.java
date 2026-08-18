package com.newmark.ehts.dto.sla;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record SetSlaPolicyTiersRequest(@NotNull @Valid List<SlaPolicyTierItemRequest> tiers) {}
