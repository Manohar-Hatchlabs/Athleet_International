package com.athleet.academy.messaging.repository;

import com.athleet.academy.messaging.domain.MessageRecipient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface MessageRecipientRepository extends JpaRepository<MessageRecipient, UUID> {

    Page<MessageRecipient> findByOrganizationIdAndRecipientUserIdOrderByCreatedAtDesc(
            UUID organizationId, UUID recipientUserId, Pageable pageable);

    long countByOrganizationIdAndRecipientUserIdAndReadAtIsNull(UUID organizationId, UUID recipientUserId);

    Optional<MessageRecipient> findByIdAndOrganizationIdAndRecipientUserId(
            UUID id, UUID organizationId, UUID recipientUserId);
}
