package com.athleet.academy.messaging.domain;

import com.athleet.core.common.persistence.BaseEntity;
import com.athleet.core.notification.domain.MessageChannel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "message_campaign")
public class MessageCampaign extends BaseEntity {

    @Column(name = "organization_id", nullable = false, updatable = false)
    private UUID organizationId;

    @Column(name = "sender_user_id", nullable = false, updatable = false)
    private UUID senderUserId;

    @Column(name = "sender_name", nullable = false)
    private String senderName;

    @Enumerated(EnumType.STRING)
    @Column(name = "recipient_scope", nullable = false)
    private RecipientScope recipientScope;

    @Column(name = "target_id")
    private UUID targetId;

    @Column(name = "target_label", nullable = false)
    private String targetLabel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MessageChannel channel;

    private String subject;

    @Column(nullable = false)
    private String body;

    @Column(name = "recipient_count", nullable = false)
    private int recipientCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryStatus status;

    @Column(name = "sent_at", nullable = false)
    private Instant sentAt;

    protected MessageCampaign() {
    }

    public MessageCampaign(UUID organizationId, UUID senderUserId, String senderName,
                           RecipientScope recipientScope, UUID targetId, String targetLabel,
                           MessageChannel channel, String subject, String body,
                           int recipientCount, DeliveryStatus status) {
        this.organizationId = organizationId;
        this.senderUserId = senderUserId;
        this.senderName = senderName;
        this.recipientScope = recipientScope;
        this.targetId = targetId;
        this.targetLabel = targetLabel;
        this.channel = channel;
        this.subject = subject;
        this.body = body;
        this.recipientCount = recipientCount;
        this.status = status;
        this.sentAt = Instant.now();
    }

    public UUID getOrganizationId() { return organizationId; }
    public UUID getSenderUserId() { return senderUserId; }
    public String getSenderName() { return senderName; }
    public RecipientScope getRecipientScope() { return recipientScope; }
    public UUID getTargetId() { return targetId; }
    public String getTargetLabel() { return targetLabel; }
    public MessageChannel getChannel() { return channel; }
    public String getSubject() { return subject; }
    public String getBody() { return body; }
    public int getRecipientCount() { return recipientCount; }
    public DeliveryStatus getStatus() { return status; }
    public Instant getSentAt() { return sentAt; }
}
