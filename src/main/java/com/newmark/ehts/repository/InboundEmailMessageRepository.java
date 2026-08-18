package com.newmark.ehts.repository;

import com.newmark.ehts.domain.entity.InboundEmailMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface InboundEmailMessageRepository extends JpaRepository<InboundEmailMessage, UUID> {}
