package com.newmark.ehts.service;

import com.newmark.ehts.config.AppProperties;
import com.newmark.ehts.domain.entity.Organization;
import com.newmark.ehts.domain.entity.User;
import com.newmark.ehts.domain.entity.UserRoleAssignment;
import com.newmark.ehts.domain.enums.RequesterRoleTier;
import com.newmark.ehts.domain.enums.UserRole;
import com.newmark.ehts.dto.auth.AuthResponseDetailDto;
import com.newmark.ehts.dto.auth.DevLoginRequest;
import com.newmark.ehts.dto.auth.DevRegisterRequest;
import com.newmark.ehts.dto.auth.EntraProfileDetailDto;
import com.newmark.ehts.dto.auth.LoginConfigDto;
import com.newmark.ehts.mapper.ReferenceMapper;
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
import java.util.List;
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
	private final ReferenceMapper refs;

	public AuthService(
			UserRepository users,
			OrganizationRepository organizations,
			UserRoleAssignmentRepository roles,
			PasswordEncoder encoder,
			JwtService jwt,
			AppProperties appProperties,
			MicrosoftGraphService graph,
			ReferenceMapper refs) {
		this.users = users;
		this.organizations = organizations;
		this.roles = roles;
		this.encoder = encoder;
		this.jwt = jwt;
		this.appProperties = appProperties;
		this.graph = graph;
		this.refs = refs;
	}

	public LoginConfigDto loginConfig() {
		boolean development = appProperties.isDevelopment();
		return new LoginConfigDto(appProperties.environment(), development, !development);
	}

	@Transactional
	public AuthResponseDetailDto register(DevRegisterRequest request) {
		requireDev();
		if (users.findByEmailIgnoreCase(request.email().trim()).isPresent()) {
			throw new IllegalStateException("A user with this email already exists.");
		}
		Organization org = activeOrganization();
		User user = new User();
		user.setOrganizationId(org.getId());
		user.setEmail(request.email().trim().toLowerCase());
		user.setPasswordHash(encoder.encode(request.password()));
		user.setDisplayName(request.displayName().trim());
		user.setRequesterRoleTier(request.requesterRoleTier() == null ? RequesterRoleTier.Associate : request.requesterRoleTier());
		user.setCreatedBy(user.getId());
		users.save(user);
		assignEmployeeRole(user, org.getId());
		return authResponse(user, null);
	}

	@Transactional
	public AuthResponseDetailDto login(DevLoginRequest request) {
		requireDev();
		return authenticate(request.email(), request.password(), false);
	}

	@Transactional
	public AuthResponseDetailDto adminLogin(DevLoginRequest request) {
		if (appProperties.isDevelopment()) {
			throw new NoSuchEndpointException();
		}
		return authenticate(request.email(), request.password(), true);
	}

	@Transactional
	public AuthResponseDetailDto microsoftLogin(String accessToken) {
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

		Organization organization = activeOrganization();
		Instant now = Instant.now();

		User user = users.findByEntraObjectId(entra.objectId())
				.or(() -> users.findByEmailIgnoreCase(email))
				.orElse(null);

		if (user == null) {
			user = new User();
			user.setOrganizationId(organization.getId());
			user.setEntraObjectId(entra.objectId());
			user.setEmail(email);
			user.setDisplayName(displayName);
			user.setEmployeeId(entra.employeeId());
			user.setJobTitle(entra.jobTitle());
			user.setDepartment(entra.department());
			user.setOfficeLocation(entra.officeLocation());
			user.setPhone(firstPhone(entra));
			user.setRequesterRoleTier(RequesterRoleTier.Associate);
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
			if (entra.employeeId() != null) {
				user.setEmployeeId(entra.employeeId());
			}
			if (entra.jobTitle() != null) {
				user.setJobTitle(entra.jobTitle());
			}
			if (entra.department() != null) {
				user.setDepartment(entra.department());
			}
			if (entra.officeLocation() != null) {
				user.setOfficeLocation(entra.officeLocation());
			}
			String phone = firstPhone(entra);
			if (phone != null) {
				user.setPhone(phone);
			}
			user.setLastLoginAt(now);
			user.touch(user.getId());
			log.info("Linked Microsoft login for existing user {} ({})", email, entra.objectId());
		}

		if (photo != null) {
			user.setProfilePhoto(photo.content());
			user.setProfilePhotoContentType(photo.contentType());
		}

		users.save(user);
		return authResponse(user, graph.toDto(entra));
	}

	private AuthResponseDetailDto authenticate(String email, String password, boolean adminOnly) {
		User user = users.findByEmailIgnoreCase(email.trim())
				.orElseThrow(() -> new BadCredentialsException("Email or password is incorrect."));
		if (!user.isActive() || user.getPasswordHash() == null || !encoder.matches(password, user.getPasswordHash())) {
			throw new BadCredentialsException("Email or password is incorrect.");
		}
		List<String> names = activeRoleNames(user);
		if (adminOnly && names.stream().noneMatch(r -> r.equals(UserRole.SystemAdmin.name()))) {
			throw new BadCredentialsException("This sign-in is restricted to system administrators.");
		}
		user.setLastLoginAt(Instant.now());
		users.save(user);
		return authResponse(user, null);
	}

	private AuthResponseDetailDto authResponse(User user, EntraProfileDetailDto entra) {
		List<String> names = activeRoleNames(user);
		JwtService.Token token = jwt.create(user, names);
		return new AuthResponseDetailDto(
				token.value(),
				token.expiresAt(),
				Duration.between(Instant.now(), token.expiresAt()).getSeconds(),
				"Bearer",
				user.getId(),
				user.getEmail(),
				user.getDisplayName(),
				names,
				refs.organization(organizations.findById(user.getOrganizationId()).orElse(null)),
				entra);
	}

	private List<String> activeRoleNames(User user) {
		Instant now = Instant.now();
		return roles.findByUserId(user.getId()).stream()
				.filter(r -> (r.getEffectiveFrom() == null || !r.getEffectiveFrom().isAfter(now))
						&& (r.getEffectiveTo() == null || r.getEffectiveTo().isAfter(now)))
				.map(r -> r.getRole().name())
				.distinct()
				.toList();
	}

	private void assignEmployeeRole(User user, UUID organizationId) {
		UserRoleAssignment role = new UserRoleAssignment();
		role.setOrganizationId(organizationId);
		role.setUserId(user.getId());
		role.setRole(UserRole.Employee);
		role.setEffectiveFrom(Instant.now());
		role.setCreatedBy(user.getId());
		roles.save(role);
	}

	private Organization activeOrganization() {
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

	public static class NoSuchEndpointException extends RuntimeException {}
}
