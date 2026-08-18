package com.newmark.ehts.web;

import com.newmark.ehts.dto.ai.LlmPublicIssuesContextDto;
import com.newmark.ehts.dto.ai.LlmTaxonomyContextDto;
import com.newmark.ehts.dto.ai.TicketClassificationRequest;
import com.newmark.ehts.dto.ai.TicketClassificationResultDto;
import com.newmark.ehts.service.TicketClassificationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiController {
	private final TicketClassificationService classification;

	public AiController(TicketClassificationService classification) {
		this.classification = classification;
	}

	@PostMapping("/classify")
	public TicketClassificationResultDto classify(@Valid @RequestBody TicketClassificationRequest request) {
		return classification.classify(request);
	}

	@GetMapping("/context/taxonomy")
	public LlmTaxonomyContextDto taxonomy() {
		return classification.taxonomy();
	}

	@GetMapping("/context/public-issues")
	public LlmPublicIssuesContextDto publicIssues() {
		return classification.publicIssues();
	}
}
