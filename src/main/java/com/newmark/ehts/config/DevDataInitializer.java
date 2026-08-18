package com.newmark.ehts.config;

import com.newmark.ehts.domain.entity.Organization;
import com.newmark.ehts.domain.entity.User;
import com.newmark.ehts.domain.entity.UserRoleAssignment;
import com.newmark.ehts.domain.enums.RequesterRoleTier;
import com.newmark.ehts.domain.enums.UserRole;
import com.newmark.ehts.repository.OrganizationRepository;
import com.newmark.ehts.repository.UserRepository;
import com.newmark.ehts.repository.UserRoleAssignmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
public class DevDataInitializer implements ApplicationRunner {
	private static final Logger log = LoggerFactory.getLogger(DevDataInitializer.class);

	private final AppProperties properties;
	private final OrganizationRepository organizations;
	private final UserRepository users;
	private final UserRoleAssignmentRepository roles;
	private final PasswordEncoder encoder;

	public DevDataInitializer(
			AppProperties properties,
			OrganizationRepository organizations,
			UserRepository users,
			UserRoleAssignmentRepository roles,
			PasswordEncoder encoder) {
		this.properties = properties;
		this.organizations = organizations;
		this.users = users;
		this.roles = roles;
		this.encoder = encoder;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (!properties.isDevelopment()) {
			return;
		}
		Organization organization = organizations.findFirstByIsActiveTrueOrderByCreatedAtAsc()
				.orElseGet(this::createDefaultOrganization);
		if (users.count() == 0) {
			createDevAdmin(organization);
		}
	}

	private Organization createDefaultOrganization() {
		var organization = new Organization();
		organization.setOrganizationId(organization.getId());
		organization.setCode("NMRK");
		organization.setName("Newmark");
		organization.setActive(true);
		organization.setCreatedBy(organization.getId());
		organizations.save(organization);
		log.info("Seeded default organization {} ({})", organization.getName(), organization.getId());
		return organization;
	}

	private void createDevAdmin(Organization organization) {
		var user = new User();
		user.setOrganizationId(organization.getId());
		user.setEmail("admin@nmrk.com");
		user.setPasswordHash(encoder.encode("DevPassword1!"));
		user.setDisplayName("Admin");
		user.setRequesterRoleTier(RequesterRoleTier.Associate);
		user.setActive(true);
		user.setCreatedBy(user.getId());
		users.save(user);

		var role = new UserRoleAssignment();
		role.setOrganizationId(organization.getId());
		role.setUserId(user.getId());
		role.setRole(UserRole.SystemAdmin);
		role.setEffectiveFrom(Instant.now());
		role.setCreatedBy(user.getId());
		roles.save(role);

		log.info("Seeded development admin {} / DevPassword1!", user.getEmail());
	}
}
