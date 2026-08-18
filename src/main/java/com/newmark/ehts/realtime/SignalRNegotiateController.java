package com.newmark.ehts.realtime;

import com.newmark.ehts.security.CurrentUser;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * ASP.NET Core SignalR negotiate endpoint — {@code POST /hubs/ehts/negotiate}.
 */
@RestController
@RequestMapping("/hubs/ehts")
public class SignalRNegotiateController {

	private final SignalRConnectionRegistry registry;
	private final CurrentUser currentUser;

	public SignalRNegotiateController(SignalRConnectionRegistry registry, CurrentUser currentUser) {
		this.registry = registry;
		this.currentUser = currentUser;
	}

	@PostMapping(value = "/negotiate", produces = MediaType.APPLICATION_JSON_VALUE)
	public Map<String, Object> negotiate(
			@RequestParam(name = "negotiateVersion", required = false, defaultValue = "1") int negotiateVersion) {
		int version = negotiateVersion <= 0 ? 0 : 1;
		var pending = registry.createPending(currentUser.id(), version >= 1);

		Map<String, Object> body = new LinkedHashMap<>();
		body.put("connectionId", pending.connectionId());
		if (version >= 1) {
			body.put("connectionToken", pending.connectionToken());
			body.put("negotiateVersion", 1);
		} else {
			body.put("negotiateVersion", 0);
		}
		body.put("availableTransports", List.of(
				Map.of("transport", "WebSockets", "transferFormats", List.of("Text", "Binary"))));
		return body;
	}
}
