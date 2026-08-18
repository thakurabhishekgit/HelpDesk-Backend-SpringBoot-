package com.newmark.ehts.service;

import com.newmark.ehts.domain.entity.Category;
import com.newmark.ehts.domain.entity.Department;
import com.newmark.ehts.domain.entity.Incident;
import com.newmark.ehts.domain.entity.SubCategory;
import com.newmark.ehts.domain.entity.Ticket;
import com.newmark.ehts.domain.enums.TicketPriority;
import com.newmark.ehts.domain.enums.TicketVisibility;
import com.newmark.ehts.dto.ai.LlmCategoryContextDto;
import com.newmark.ehts.dto.ai.LlmDepartmentContextDto;
import com.newmark.ehts.dto.ai.LlmLinkedIncidentContextDto;
import com.newmark.ehts.dto.ai.LlmPublicIncidentContextDto;
import com.newmark.ehts.dto.ai.LlmPublicIssuesContextDto;
import com.newmark.ehts.dto.ai.LlmPublicTicketContextDto;
import com.newmark.ehts.dto.ai.LlmSubCategoryContextDto;
import com.newmark.ehts.dto.ai.LlmTaxonomyContextDto;
import com.newmark.ehts.dto.ai.TicketClassificationRequest;
import com.newmark.ehts.dto.ai.TicketClassificationResultDto;
import com.newmark.ehts.dto.common.EnumDetailDto;
import com.newmark.ehts.repository.CategoryRepository;
import com.newmark.ehts.repository.DepartmentRepository;
import com.newmark.ehts.repository.IncidentRepository;
import com.newmark.ehts.repository.SubCategoryRepository;
import com.newmark.ehts.repository.TicketIncidentLinkRepository;
import com.newmark.ehts.repository.TicketRepository;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TicketClassificationService {
	private final DepartmentRepository departments;
	private final CategoryRepository categories;
	private final SubCategoryRepository subCategories;
	private final TicketRepository tickets;
	private final IncidentRepository incidents;
	private final TicketIncidentLinkRepository links;

	public TicketClassificationService(
			DepartmentRepository departments,
			CategoryRepository categories,
			SubCategoryRepository subCategories,
			TicketRepository tickets,
			IncidentRepository incidents,
			TicketIncidentLinkRepository links) {
		this.departments = departments;
		this.categories = categories;
		this.subCategories = subCategories;
		this.tickets = tickets;
		this.incidents = incidents;
		this.links = links;
	}

	public TicketClassificationResultDto classify(TicketClassificationRequest request) {
		String haystack = (request.subject() + " " + request.description()).toLowerCase(Locale.ROOT);
		Set<String> words = words(haystack);
		Department bestDept = departments.findAll().stream()
				.filter(Department::isActive)
				.max(Comparator.comparingLong(d -> score(words, d.getName(), d.getCode().name())))
				.orElse(null);
		if (bestDept == null) {
			return new TicketClassificationResultDto(
					false, null, null, null, null, null, null, null, null, 0, "none", "No active departments.");
		}
		List<Category> deptCats = categories.findAll().stream()
				.filter(c -> c.getDepartmentId().equals(bestDept.getId()) && c.isActive())
				.toList();
		Category bestCat = deptCats.stream()
				.max(Comparator.comparingLong(c -> score(words, c.getName())))
				.orElse(null);
		SubCategory bestSub = null;
		if (bestCat != null) {
			bestSub = subCategories.findAll().stream()
					.filter(s -> s.getCategoryId().equals(bestCat.getId()) && s.isActive())
					.max(Comparator.comparingLong(s -> score(words, s.getName())))
					.orElse(null);
		}
		TicketPriority priority = haystack.contains("critical") || haystack.contains("outage")
				? TicketPriority.Critical
				: haystack.contains("urgent") || haystack.contains("high")
						? TicketPriority.High
						: TicketPriority.Medium;
		TicketVisibility visibility =
				haystack.contains("public") || haystack.contains("everyone") ? TicketVisibility.Public : TicketVisibility.Private;
		int confidence = bestCat == null ? 40 : bestSub == null ? 65 : 80;
		return new TicketClassificationResultDto(
				true,
				bestDept.getId(),
				bestDept.getName(),
				bestCat == null ? null : bestCat.getId(),
				bestCat == null ? null : bestCat.getName(),
				bestSub == null ? null : bestSub.getId(),
				bestSub == null ? null : bestSub.getName(),
				EnumDetailDto.of(priority),
				EnumDetailDto.of(visibility),
				confidence,
				confidence >= 75 ? "high" : confidence >= 50 ? "medium" : "low",
				"Keyword match against department taxonomy.");
	}

	public LlmTaxonomyContextDto taxonomy() {
		Map<UUID, List<Category>> cats = categories.findAll().stream()
				.filter(Category::isActive)
				.collect(Collectors.groupingBy(Category::getDepartmentId));
		Map<UUID, List<SubCategory>> subs = subCategories.findAll().stream()
				.filter(SubCategory::isActive)
				.collect(Collectors.groupingBy(SubCategory::getCategoryId));
		return new LlmTaxonomyContextDto(departments.findAll().stream()
				.filter(Department::isActive)
				.map(d -> new LlmDepartmentContextDto(
						d.getId(),
						d.getCode().name(),
						d.getName(),
						cats.getOrDefault(d.getId(), List.of()).stream()
								.map(c -> new LlmCategoryContextDto(
										c.getId(),
										c.getName(),
										subs.getOrDefault(c.getId(), List.of()).stream()
												.map(s -> new LlmSubCategoryContextDto(s.getId(), s.getName()))
												.toList()))
								.toList()))
				.toList());
	}

	public LlmPublicIssuesContextDto publicIssues() {
		Map<UUID, Department> deptMap = departments.findAll().stream().collect(Collectors.toMap(Department::getId, d -> d));
		Map<UUID, Category> catMap = categories.findAll().stream().collect(Collectors.toMap(Category::getId, c -> c));
		Map<UUID, Incident> incidentMap = incidents.findAll().stream().collect(Collectors.toMap(Incident::getId, i -> i));
		Map<UUID, UUID> ticketIncident = links.findAll().stream()
				.collect(Collectors.toMap(l -> l.getTicketId(), l -> l.getIncidentId(), (a, b) -> a));
		List<LlmPublicTicketContextDto> publicTickets = tickets.findAll().stream()
				.filter(t -> t.getVisibility() == TicketVisibility.Public)
				.sorted(Comparator.comparing(Ticket::getCreatedAt).reversed())
				.limit(50)
				.map(t -> {
					Incident linked = ticketIncident.containsKey(t.getId()) ? incidentMap.get(ticketIncident.get(t.getId())) : null;
					Department dept = deptMap.get(t.getAssignedDepartmentId());
					Category cat = t.getCategoryId() == null ? null : catMap.get(t.getCategoryId());
					return new LlmPublicTicketContextDto(
							t.getId(),
							t.getTicketNumber(),
							t.getSubject(),
							t.getDescription(),
							dept == null ? "Unknown" : dept.getName(),
							cat == null ? null : cat.getName(),
							t.getStatus().name(),
							t.getCreatedAt(),
							linked == null
									? null
									: new LlmLinkedIncidentContextDto(
											linked.getId(),
											linked.getIncidentNumber(),
											linked.getTitle(),
											deptMap.getOrDefault(linked.getOwnerDepartmentId(), dept) == null
													? "Unknown"
													: deptMap.get(linked.getOwnerDepartmentId()).getName(),
											linked.getStatus().name(),
											linked.getSeverity().name()));
				})
				.toList();
		List<LlmPublicIncidentContextDto> publicIncidents = incidents.findAll().stream()
				.filter(i -> i.getVisibility() == TicketVisibility.Public)
				.sorted(Comparator.comparing(Incident::getCreatedAt).reversed())
				.limit(50)
				.map(i -> {
					Department dept = deptMap.get(i.getOwnerDepartmentId());
					return new LlmPublicIncidentContextDto(
							i.getId(),
							i.getIncidentNumber(),
							i.getTitle(),
							i.getDescription(),
							dept == null ? "Unknown" : dept.getName(),
							i.getStatus().name(),
							i.getSeverity().name(),
							i.getCreatedAt());
				})
				.toList();
		return new LlmPublicIssuesContextDto(publicTickets, publicIncidents);
	}

	private static Set<String> words(String text) {
		return new HashSet<>(Arrays.asList(text.toLowerCase(Locale.ROOT).split("\\W+")));
	}

	private static long score(Set<String> words, String... names) {
		return Arrays.stream(names)
				.flatMap(n -> Arrays.stream(n.toLowerCase(Locale.ROOT).split("\\W+")))
				.filter(words::contains)
				.count();
	}
}
