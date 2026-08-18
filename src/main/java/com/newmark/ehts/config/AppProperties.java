package com.newmark.ehts.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Arrays;
import java.util.List;

@ConfigurationProperties(prefix = "ehts")
public record AppProperties(
		String environment,
		Cors cors,
		Ai ai,
		AzureAd azureAd) {

	public AppProperties {
		environment = environment == null || environment.isBlank() ? "Development" : environment;
		cors = cors == null ? new Cors("http://localhost:5173,http://localhost:5174") : cors;
		ai = ai == null ? new Ai(true) : ai;
		azureAd = azureAd == null ? new AzureAd("", "") : azureAd;
	}

	public boolean isDevelopment() {
		return "Development".equalsIgnoreCase(environment)
				|| "dev".equalsIgnoreCase(environment);
	}

	public record Cors(String allowedOrigins) {
		public List<String> originList() {
			if (allowedOrigins == null || allowedOrigins.isBlank()) {
				return List.of();
			}
			return Arrays.stream(allowedOrigins.split(","))
					.map(String::trim)
					.filter(s -> !s.isEmpty())
					.toList();
		}
	}

	public record Ai(boolean duplicateTicketDetectionEnabled) {}

	public record AzureAd(String tenantId, String clientId) {
		public AzureAd {
			tenantId = tenantId == null ? "" : tenantId;
			clientId = clientId == null ? "" : clientId;
		}
	}
}
