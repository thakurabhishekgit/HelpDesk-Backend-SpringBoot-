package com.newmark.ehts.service;

import com.newmark.ehts.domain.entity.Entities;
import com.newmark.ehts.domain.enums.AppEnums;
import com.newmark.ehts.dto.common.DtoModels;
import com.newmark.ehts.repository.PlatformFeedbackRepository;
import com.newmark.ehts.repository.UserRepository;
import com.newmark.ehts.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class FeedbackService {
	private final PlatformFeedbackRepository feedback;
	private final UserRepository users;
	private final CurrentUser current;

	public FeedbackService(
			PlatformFeedbackRepository feedback, UserRepository users, CurrentUser current) {
		this.feedback = feedback;
		this.users = users;
		this.current = current;
	}

	@Transactional
	public Map<String, Object> create(AppEnums.FeedbackCategory category, String message, Integer rating) {
		var user = users.findById(current.id()).orElseThrow();
		var item = new Entities.PlatformFeedback();
		item.setOrganizationId(user.getOrganizationId());
		item.setSubmittedByUserId(user.getId());
		item.setCategory(category);
		item.setMessage(message);
		item.setRating(rating);
		item.setCreatedBy(user.getId());
		return EntityViews.of(feedback.save(item));
	}

	public DtoModels.PagedResultDto<Map<String, Object>> mine(int skip, int take) {
		return DtoModels.PagedResultDto.slice(
				feedback.findAll().stream()
						.filter(item -> item.getSubmittedByUserId().equals(current.id()))
						.map(EntityViews::of)
						.toList(),
				skip,
				take);
	}

	public DtoModels.PagedResultDto<Map<String, Object>> all(int skip, int take) {
		return DtoModels.PagedResultDto.slice(
				feedback.findAll().stream().map(EntityViews::of).toList(), skip, take);
	}
}
