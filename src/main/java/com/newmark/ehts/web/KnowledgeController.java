package com.newmark.ehts.web;

import com.newmark.ehts.dto.knowledge.KnowledgeArticleDetailDto;
import com.newmark.ehts.dto.knowledge.KnowledgeArticleSummaryDto;
import com.newmark.ehts.dto.knowledge.KnowledgeAttachmentDto;
import com.newmark.ehts.dto.knowledge.SaveKnowledgeArticleRequest;
import com.newmark.ehts.dto.knowledge.SetKnowledgeArticlePublishStateRequest;
import com.newmark.ehts.security.AuthRoles;
import com.newmark.ehts.service.KnowledgeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {
	private final KnowledgeService service;

	public KnowledgeController(KnowledgeService service) {
		this.service = service;
	}

	@GetMapping
	public List<KnowledgeArticleSummaryDto> published() {
		return service.list(false);
	}

	@GetMapping("/manage")
	@PreAuthorize(AuthRoles.ADMIN)
	public List<KnowledgeArticleSummaryDto> manage() {
		return service.list(true);
	}

	@GetMapping("/{id}")
	public KnowledgeArticleDetailDto get(@PathVariable UUID id, Authentication authentication) {
		return service.get(id, isAdmin(authentication));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize(AuthRoles.ADMIN)
	public KnowledgeArticleDetailDto create(@Valid @RequestBody SaveKnowledgeArticleRequest request) {
		return service.create(request);
	}

	@PutMapping("/{id}")
	@PreAuthorize(AuthRoles.ADMIN)
	public KnowledgeArticleDetailDto update(
			@PathVariable UUID id, @Valid @RequestBody SaveKnowledgeArticleRequest request) {
		return service.update(id, request);
	}

	@PostMapping("/{id}/publish-state")
	@PreAuthorize(AuthRoles.ADMIN)
	public KnowledgeArticleDetailDto publish(
			@PathVariable UUID id, @Valid @RequestBody SetKnowledgeArticlePublishStateRequest request) {
		return service.publish(id, request.isPublished());
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@PreAuthorize(AuthRoles.ADMIN)
	public void delete(@PathVariable UUID id) {
		service.delete(id);
	}

	@PostMapping(path = "/{id}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize(AuthRoles.ADMIN)
	public KnowledgeAttachmentDto addAttachment(@PathVariable UUID id, @RequestPart("file") MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new IllegalArgumentException("A non-empty PDF file is required.");
		}
		String contentType = file.getContentType() == null ? "application/pdf" : file.getContentType();
		return service.addAttachment(id, file.getOriginalFilename(), contentType, file.getSize());
	}

	@GetMapping("/{id}/attachments/{attachmentId}/content")
	public ResponseEntity<byte[]> content(@PathVariable UUID id, @PathVariable UUID attachmentId) {
		service.requireAttachment(id, attachmentId);
		return ResponseEntity.notFound().build();
	}

	@DeleteMapping("/{id}/attachments/{attachmentId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@PreAuthorize(AuthRoles.ADMIN)
	public void deleteAttachment(@PathVariable UUID id, @PathVariable UUID attachmentId) {
		service.deleteAttachment(id, attachmentId);
	}

	private static boolean isAdmin(Authentication authentication) {
		return authentication != null
				&& authentication.getAuthorities().stream().anyMatch(a -> "ROLE_SystemAdmin".equals(a.getAuthority()));
	}
}
