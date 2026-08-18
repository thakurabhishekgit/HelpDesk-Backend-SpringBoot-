package com.newmark.ehts.service;

import com.newmark.ehts.config.AppProperties;
import com.newmark.ehts.domain.entity.Entities;
import com.newmark.ehts.domain.enums.AppEnums;
import com.newmark.ehts.repository.OrganizationRepository;
import com.newmark.ehts.repository.UserRepository;
import com.newmark.ehts.repository.UserRoleAssignmentRepository;
import com.newmark.ehts.security.JwtService;
import com.newmark.ehts.web.advice.GlobalExceptionHandler.UnauthorizedAccessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AuthService {
	private static final Logger log = LoggerFactory.getLogger(AuthService.class);

	private final UserRepository users;
	private final OrganizationRepository organizations;
	private final UserRoleAssignmentRepository roles;
	private final PasswordEncoder encoder;
	private final JwtService jwt;
	private final AppProperties appProperties;
	private final MicrosoftGraphService graph;

	public AuthService(
			UserRepository users,
			OrganizationRepository organizations,
			UserRoleAssignmentRepository roles,
			PasswordEncoder encoder,
			JwtService jwt,
			AppProperties appProperties,
			MicrosoftGraphService graph) {
		this.users = users;
		this.organizations = organizations;
		this.roles = roles;
		this.encoder = encoder;
		this.jwt = jwt;
		this.appProperties = appProperties;
		this.graph = graph;
	}

	public Map<String, Object> loginConfig() {
		boolean development = appProperties.isDevelopment();
		var azureAd = appProperties.azureAd();
		boolean microsoftConfigured = azureAd.tenantId() != null && !azureAd.tenantId().isBlank()
				&& azureAd.clientId() != null && !azureAd.clientId().isBlank();
		Map<String, Object> cfg = new LinkedHashMap<>();
		cfg.put("environment", appProperties.environment());
		cfg.put("devLoginEnabled", development);
		cfg.put("adminLoginEnabled", !development);
		cfg.put("microsoftLoginEnabled", microsoftConfigured);
		cfg.put("azureAdTenantId", azureAd.tenantId());
		cfg.put("azureAdClientId", azureAd.clientId());
		return cfg;
	}

	@Transactional
	public Map<String, Object> register(String email, String password, String displayName, AppEnums.RequesterRoleTier tier) {
		requireDev();
		if (users.findByEmailIgnoreCase(email.trim()).isPresent()) {
			throw new IllegalStateException("A user with this email already exists.");
		}
		Entities.Organization org = activeOrganization();
		Entities.User user = new Entities.User();
		user.setOrganizationId(org.getId());
		user.setEmail(email.trim().toLowerCase());
		user.setPasswordHash(encoder.encode(password));
		user.setDisplayName(displayName.trim());
		user.setRequesterRoleTier(tier == null ? AppEnums.RequesterRoleTier.Associate : tier);
		user.setCreatedBy(user.getId());
		users.save(user);
		assignEmployeeRole(user, org.getId());
		return authResponse(user, null);
	}

	@Transactional
	public Map<String, Object> login(String email, String password) {
		requireDev();
		return authenticate(email, password, false);
	}

	@Transactional
	public Map<String, Object> adminLogin(String email, String password) {
		if (appProperties.isDevelopment()) {
			throw new NoSuchEndpointException();
		}
		return authenticate(email, password, true);
	}

	/**
	 * Microsoft Entra / Graph login — same contract as .NET POST /api/auth/microsoft-login.
	 * Accepts SPA MSAL access token, loads /me (+ photo), JIT-provisions or links user, returns app JWT.
	 */
	@Transactional
	public Map<String, Object> microsoftLogin(String accessToken) {
		if (accessToken == null || accessToken.isBlank()) {
			throw new UnauthorizedAccessException("Access token is required.");
		}

		MicrosoftGraphService.EntraProfile entra = graph.getCurrentUser(accessToken.trim());
		MicrosoftGraphService.ProfilePhoto photo = graph.getProfilePhoto(accessToken.trim());

		log.info("Microsoft login Graph profile: ObjectId={}, Mail={}, UPN={}, JobTitle={}, Department={}",
				entra.objectId(), entra.mail(), entra.userPrincipalName(), entra.jobTitle(), entra.department());

		String email = resolveEmail(entra);
		String displayName = (entra.displayName() == null || entra.displayName().isBlank())
				? email
				: entra.displayName().trim();

		Entities.Organization organization = activeOrganization();
		Instant now = Instant.now();

		Entities.User user = users.findByEntraObjectId(entra.objectId())
				.or(() -> users.findByEmailIgnoreCase(email))
				.orElse(null);

		if (user == null) {
			user = new Entities.User();
			user.setOrganizationId(organization.getId());
			user.setEntraObjectId(entra.objectId());
			user.setEmail(email);
			user.setDisplayName(displayName);
			user.setEmployeeId(entra.employeeId());
			user.setJobTitle(entra.jobTitle());
			user.setDepartment(entra.department());
			user.setOfficeLocation(entra.officeLocation());
			user.setPhone(firstPhone(entra));
			user.setRequesterRoleTier(AppEnums.RequesterRoleTier.Associate);
			user.setActive(true);
			user.setCreatedAt(now);
			user.setCreatedBy(UUID.fromString("00000000-0000-0000-0000-000000000000"));
			user.setLastLoginAt(now);
			users.save(user);
			assignEmployeeRole(user, organization.getId());
			log.info("JIT provisioned Microsoft user {} ({})", email, entra.objectId());
		} else {
			if (!user.isActive()) {
				throw new UnauthorizedAccessException("Your account is disabled. Contact an administrator.");
			}
			user.setEntraObjectId(entra.objectId());
			user.setDisplayName(displayName);
			user.setEmail(email);
			if (entra.employeeId() != null) user.setEmployeeId(entra.employeeId());
			if (entra.jobTitle() != null) user.setJobTitle(entra.jobTitle());
			if (entra.department() != null) user.setDepartment(entra.department());
			if (entra.officeLocation() != null) user.setOfficeLocation(entra.officeLocation());
			String phone = firstPhone(entra);
			if (phone != null) user.setPhone(phone);
			user.setLastLoginAt(now);
			user.touch(user.getId());
			log.info("Linked Microsoft login for existing user {} ({})", email, entra.objectId());
		}

		if (photo != null) {
			user.setProfilePhoto(photo.content());
			user.setProfilePhotoContentType(photo.contentType());
		}

		users.save(user);
		return authResponse(user, entra);
	}

	private Map<String, Object> authenticate(String email, String password, boolean adminOnly) {
		Entities.User user = users.findByEmailIgnoreCase(email.trim())
				.orElseThrow(() -> new BadCredentialsException("Email or password is incorrect."));
		if (!user.isActive() || user.getPasswordHash() == null || !encoder.matches(password, user.getPasswordHash())) {
			throw new BadCredentialsException("Email or password is incorrect.");
		}
		List<String> names = activeRoleNames(user);
		if (adminOnly && names.stream().noneMatch(r -> r.equals(AppEnums.UserRole.SystemAdmin.name()))) {
			throw new BadCredentialsException("This sign-in is restricted to system administrators.");
		}
		user.setLastLoginAt(Instant.now());
		users.save(user);
		return authResponse(user, null);
	}

	private Map<String, Object> authResponse(Entities.User user, MicrosoftGraphService.EntraProfile entra) {
		List<String> names = activeRoleNames(user);
		JwtService.Token token = jwt.create(user, names);
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("token", token.value());
		out.put("expiresAt", token.expiresAt());
		out.put("expiresInSeconds", Duration.between(Instant.now(), token.expiresAt()).getSeconds());
		out.put("tokenType", "Bearer");
		out.put("userId", user.getId());
		out.put("email", user.getEmail());
		out.put("displayName", user.getDisplayName());
		out.put("roles", names);

		Entities.Organization org = organizations.findById(user.getOrganizationId()).orElse(null);
		if (org != null) {
			Map<String, Object> orgDto = new LinkedHashMap<>();
			orgDto.put("id", org.getId());
			orgDto.put("code", org.getCode());
			orgDto.put("name", org.getName());
			orgDto.put("isActive", org.isActive());
			out.put("organization", orgDto);
		}
		if (entra != null) {
			out.put("entraProfile", graph.toDto(entra));
		}
		return out;
	}

	private List<String> activeRoleNames(Entities.User user) {
		Instant now = Instant.now();
		return roles.findByUserId(user.getId()).stream()
				.filter(r -> (r.getEffectiveFrom() == null || !r.getEffectiveFrom().isAfter(now))
						&& (r.getEffectiveTo() == null || r.getEffectiveTo().isAfter(now)))
				.map(r -> r.getRole().name())
				.distinct()
				.toList();
	}

	private void assignEmployeeRole(Entities.User user, UUID organizationId) {
		Entities.UserRoleAssignment role = new Entities.UserRoleAssignment();
		role.setOrganizationId(organizationId);
		role.setUserId(user.getId());
		role.setRole(AppEnums.UserRole.Employee);
		role.setEffectiveFrom(Instant.now());
		role.setCreatedBy(user.getId());
		roles.save(role);
	}

	private Entities.Organization activeOrganization() {
		return organizations.findFirstByIsActiveTrueOrderByCreatedAtAsc()
				.or(() -> organizations.findAll().stream().findFirst())
				.orElseThrow(() -> new IllegalStateException("No active organization is configured."));
	}

	private static String resolveEmail(MicrosoftGraphService.EntraProfile profile) {
		String email = (profile.mail() != null && !profile.mail().isBlank())
				? profile.mail()
				: profile.userPrincipalName();
		if (email == null || email.isBlank()) {
			throw new UnauthorizedAccessException("Microsoft account does not have an email address.");
		}
		return email.trim().toLowerCase();
	}

	private static String firstPhone(MicrosoftGraphService.EntraProfile p) {
		if (p.mobilePhone() != null && !p.mobilePhone().isBlank()) {
			return p.mobilePhone();
		}
		if (p.businessPhones() != null && !p.businessPhones().isEmpty()) {
			return p.businessPhones().getFirst();
		}
		return null;
	}

	private void requireDev() {
		if (!appProperties.isDevelopment()) {
			throw new NoSuchEndpointException();
		}
	}

	/** Signals AuthController to return 404 (matches .NET NotFound for wrong env). */
	public static class NoSuchEndpointException extends RuntimeException {}
}
