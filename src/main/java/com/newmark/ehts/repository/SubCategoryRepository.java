package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.SubCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface SubCategoryRepository extends JpaRepository<SubCategory, UUID>, JpaSpecificationExecutor<SubCategory> {}
