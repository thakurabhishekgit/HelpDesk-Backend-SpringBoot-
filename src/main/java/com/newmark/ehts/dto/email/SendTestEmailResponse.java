package com.newmark.ehts.dto.email;

public record SendTestEmailResponse(
		boolean sent, String from, String to, String subject, String outlookWebLink, String graphMessageId) {}
