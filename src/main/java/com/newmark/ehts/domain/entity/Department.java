package com.newmark.ehts.domain.entity;

import com.newmark.ehts.domain.enums.DepartmentCode;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Departments")
@SQLRestriction("\"IsDeleted\" = false")
@Getter
@Setter
public class Department extends AuditableEntity {
	@Convert(converter = IntEnumConverter.DepartmentCodeConv.class)
	@Column(name = "Code", nullable = false)
	private DepartmentCode code;

	@Column(name = "Name", nullable = false, length = 200)
	private String name;

	@Column(name = "Description", length = 1000)
	private String description;

	@Column(name = "EmailAlias", length = 256)
	private String emailAlias;

	@Column(name = "IsActive", nullable = false)
	private boolean isActive = true;

	@Column(name = "SortOrder", nullable = false)
	private int sortOrder;

	@OneToMany(mappedBy = "department")
	private List<Category> categories = new ArrayList<>();
}
