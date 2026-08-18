package com.newmark.ehts.service;

import com.newmark.ehts.domain.entity.PlatformFeedback;
import com.newmark.ehts.dto.common.PagedResultDto;
import com.newmark.ehts.dto.feedback.CreatePlatformFeedbackRequest;
import com.newmark.ehts.dto.feedback.PlatformFeedbackDetailDto;
import com.newmark.ehts.dto.common.EnumDetailDto;
import com.newmark.ehts.mapper.ReferenceMapper;
import com.newmark.ehts.repository.PlatformFeedbackRepository;
import com.newmark.ehts.repository.UserRepository;
import com.newmark.ehts.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeedbackService {
	private final PlatformFeedbackRepository feedback;
	private final UserRepository users;
	private final CurrentUser current;
	private final ReferenceMapper refs;

	public FeedbackService(
			PlatformFeedbackRepository feedback, UserRepository users, CurrentUser current, ReferenceMapper refs) {
		this.feedback = feedback;
		this.users = users;
		this.current = current;
		this.refs = refs;
	}

	@Transactional
	public PlatformFeedbackDetailDto create(CreatePlatformFeedbackRequest request) {
		var user = users.findById(current.id()).orElseThrow();
		var item = new PlatformFeedback();
		item.setOrganizationId(user.getOrganizationId());
		item.setSubmittedByUserId(user.getId());
		item.setCategory(request.category());
		item.setMessage(request.message());
		item.setRating(request.rating());
		item.setCreatedBy(user.getId());
		return toDto(feedback.save(item));
	}

	public PagedResultDto<PlatformFeedbackDetailDto> mine(int skip, int take) {
		return PagedResultDto.slice(
				feedback.findBySubmittedByUserId(current.id()).stream().map(this::toDto).toList(), skip, take);
	}

	public PagedResultDto<PlatformFeedbackDetailDto> all(int skip, int take) {
		return PagedResultDto.slice(feedback.findAll().stream().map(this::toDto).toList(), skip, take);
	}

	private PlatformFeedbackDetailDto toDto(PlatformFeedback item) {
		return new PlatformFeedbackDetailDto(
				item.getId(),
				EnumDetailDto.of(item.getCategory()),
				item.getRating(),
				item.getMessage(),
				refs.user(users.findById(item.getSubmittedByUserId()).orElse(null)),
				item.getCreatedAt());
	}
}
