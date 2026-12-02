package com.athleet.academy.messaging.repository;

import com.athleet.academy.messaging.domain.MessageCampaign;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface MessageCampaignRepository extends JpaRepository<MessageCampaign, UUID> {

    Page<MessageCampaign> findByOrganizationIdOrderBySentAtDesc(UUID organizationId, Pageable pageable);

    List<MessageCampaign> findByIdIn(Collection<UUID> ids);
}
