package com.athleet.academy.messaging.repository;

import com.athleet.academy.messaging.domain.MessageCampaign;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface MessageCampaignRepository extends JpaRepository<MessageCampaign, UUID> {

    Page<MessageCampaign> findByOrganizationIdOrderBySentAtDesc(UUID organizationId, Pageable pageable);

    List<MessageCampaign> findByIdIn(Collection<UUID> ids);

    /** What class staff may see: their own sends, and anything sent to their class or one of its batches. */
    @Query("""
            select c from MessageCampaign c where c.organizationId = :orgId
              and (c.senderUserId = :userId
                   or (c.recipientScope = com.athleet.academy.messaging.domain.RecipientScope.CENTER and c.targetId = :centerId)
                   or (c.recipientScope = com.athleet.academy.messaging.domain.RecipientScope.BATCH and c.targetId in :batchIds))
            order by c.sentAt desc
            """)
    Page<MessageCampaign> findVisibleToCenter(UUID orgId, UUID userId, UUID centerId, Collection<UUID> batchIds,
                                             Pageable pageable);
}
