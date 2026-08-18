package com.newmark.ehts.domain.entity;

import com.newmark.ehts.domain.enums.RequesterRoleTier;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "Users")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class User extends AuditableEntity {
	@Column(name = "EntraObjectId", length = 100)
	private String entraObjectId;

	@Column(name = "Email", nullable = false, length = 256)
	private String email;

	@Column(name = "PasswordHash", length = 500)
	private String passwordHash;

	@Column(name = "DisplayName", nullable = false, length = 200)
	private String displayName;

	@Column(name = "EmployeeId", length = 50)
	private String employeeId;

	@Column(name = "JobTitle", length = 200)
	private String jobTitle;

	@Column(name = "Department", length = 200)
	private String department;

	@Column(name = "OfficeLocation", length = 200)
	private String officeLocation;

	@Column(name = "Phone", length = 50)
	private String phone;

	@Column(name = "ProfilePhoto")
	private byte[] profilePhoto;

	@Column(name = "ProfilePhotoContentType", length = 100)
	private String profilePhotoContentType;

	@Column(name = "PrimaryDepartmentId")
	private UUID primaryDepartmentId;

	@Convert(converter = IntEnumConverter.RequesterRoleTierConv.class)
	@Column(name = "RequesterRoleTier", nullable = false)
	private RequesterRoleTier requesterRoleTier;

	@Column(name = "IsActive", nullable = false)
	private boolean isActive = true;

	@Column(name = "LastLoginAt")
	private Instant lastLoginAt;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "OrganizationId", insertable = false, updatable = false)
	private Organization organization;

	@OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<UserRoleAssignment> roleAssignments = new ArrayList<>();

	@OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<UserDepartmentAccess> departmentAccess = new ArrayList<>();

	public boolean hasProfilePhoto() {
		return profilePhoto != null && profilePhoto.length > 0;
	}
}
