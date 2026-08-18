package com.newmark.ehts.web;

import com.newmark.ehts.dto.metadata.MetadataEnumsDto;
import com.newmark.ehts.service.MetadataService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/metadata")
public class MetadataController {
	private final MetadataService service;

	public MetadataController(MetadataService service) {
		this.service = service;
	}

	@GetMapping("/enums")
	public MetadataEnumsDto enums() {
		return service.enums();
	}
}
