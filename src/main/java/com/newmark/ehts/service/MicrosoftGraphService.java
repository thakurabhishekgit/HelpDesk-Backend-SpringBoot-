package com.newmark.ehts.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.newmark.ehts.web.advice.GlobalExceptionHandler.UnauthorizedAccessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class MicrosoftGraphService {
	private static final Logger log = LoggerFactory.getLogger(MicrosoftGraphService.class);
	private static final String ME =
			"https://graph.microsoft.com/v1.0/me?$select=id,displayName,mail,userPrincipalName,jobTitle,department,officeLocation,mobilePhone,businessPhones,employeeId";
	private static final String PHOTO = "https://graph.microsoft.com/v1.0/me/photo/$value";

	private final RestClient restClient = RestClient.create();

	public EntraProfile getCurrentUser(String accessToken) {
		try {
			GraphUserResponse graphUser = restClient.get()
					.uri(ME)
					.header("Authorization", "Bearer " + accessToken)
					.accept(MediaType.APPLICATION_JSON)
					.retrieve()
					.body(GraphUserResponse.class);

			if (graphUser == null || graphUser.id() == null || graphUser.id().isBlank()) {
				throw new GraphException("Microsoft Graph returned an empty profile.");
			}

			log.info("Microsoft Graph /me OK: Id={}, Mail={}, UPN={}, DisplayName={}",
					graphUser.id(), graphUser.mail(), graphUser.userPrincipalName(), graphUser.displayName());

			return new EntraProfile(
					graphUser.id(),
					graphUser.displayName(),
					graphUser.mail(),
					graphUser.userPrincipalName(),
					graphUser.jobTitle(),
					graphUser.department(),
					graphUser.officeLocation(),
					graphUser.mobilePhone(),
					graphUser.businessPhones(),
					graphUser.employeeId());
		} catch (RestClientResponseException ex) {
			log.warn("Microsoft Graph /me failed: {} {}", ex.getStatusCode().value(), ex.getResponseBodyAsString());
			if (ex.getStatusCode().value() == 401) {
				throw new UnauthorizedAccessException("Microsoft access token is invalid or expired.");
			}
			throw new GraphException("Failed to load profile from Microsoft Graph.");
		}
	}

	public ProfilePhoto getProfilePhoto(String accessToken) {
		try {
			byte[] bytes = restClient.get()
					.uri(PHOTO)
					.header("Authorization", "Bearer " + accessToken)
					.retrieve()
					.onStatus(status -> status.value() == 404, (req, res) -> {
						throw new PhotoNotFound();
					})
					.onStatus(HttpStatusCode::isError, (req, res) -> {
						throw new RestClientResponseException(
								"photo failed", res.getStatusCode().value(), res.getStatusText(),
								res.getHeaders(), null, null);
					})
					.body(byte[].class);

			if (bytes == null || bytes.length == 0) {
				return null;
			}
			log.info("Microsoft Graph profile photo loaded ({} bytes)", bytes.length);
			return new ProfilePhoto(bytes, "image/jpeg");
		} catch (PhotoNotFound ex) {
			log.info("Microsoft Graph profile photo not set for user");
			return null;
		} catch (Exception ex) {
			log.warn("Microsoft Graph photo skipped: {}", ex.getMessage());
			return null;
		}
	}

	public Map<String, Object> toDto(EntraProfile p) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("objectId", p.objectId());
		m.put("displayName", p.displayName());
		m.put("mail", p.mail());
		m.put("userPrincipalName", p.userPrincipalName());
		m.put("jobTitle", p.jobTitle());
		m.put("department", p.department());
		m.put("officeLocation", p.officeLocation());
		m.put("mobilePhone", p.mobilePhone());
		m.put("businessPhones", p.businessPhones() == null ? List.of() : p.businessPhones());
		m.put("employeeId", p.employeeId());
		return m;
	}

	public record EntraProfile(
			String objectId,
			String displayName,
			String mail,
			String userPrincipalName,
			String jobTitle,
			String department,
			String officeLocation,
			String mobilePhone,
			List<String> businessPhones,
			String employeeId) {}

	public record ProfilePhoto(byte[] content, String contentType) {}

	public static class GraphException extends RuntimeException {
		public GraphException(String message) {
			super(message);
		}
	}

	private static class PhotoNotFound extends RuntimeException {}

	@JsonIgnoreProperties(ignoreUnknown = true)
	private record GraphUserResponse(
			String id,
			String displayName,
			String mail,
			String userPrincipalName,
			String jobTitle,
			String department,
			String officeLocation,
			String mobilePhone,
			List<String> businessPhones,
			String employeeId) {}
}
