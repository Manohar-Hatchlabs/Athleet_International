package com.athleet.academy.messaging.repository;

import com.athleet.academy.messaging.domain.MessageTemplate;
import com.athleet.core.notification.domain.MessageChannel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MessageTemplateRepository extends JpaRepository<MessageTemplate, UUID> {

    List<MessageTemplate> findByOrganizationIdAndActiveTrueOrderByNameAsc(UUID organizationId);

    List<MessageTemplate> findByOrganizationIdAndChannelAndActiveTrueOrderByNameAsc(UUID organizationId, MessageChannel channel);

    Optional<MessageTemplate> findByIdAndOrganizationId(UUID id, UUID organizationId);
}
