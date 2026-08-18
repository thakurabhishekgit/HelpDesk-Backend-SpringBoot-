package com.newmark.ehts.dto.incident;

import com.newmark.ehts.dto.ticket.UserReferenceDto;

import java.util.UUID;

public record IncidentSourceTicketDto(UUID id, String ticketNumber, UserReferenceDto requester) {}
