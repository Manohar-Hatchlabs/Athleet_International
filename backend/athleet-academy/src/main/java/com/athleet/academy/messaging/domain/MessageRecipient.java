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
@Table(name = "message_recipient")
public class MessageRecipient extends BaseEntity {

    @Column(name = "campaign_id", nullable = false, updatable = false)
    private UUID campaignId;

    @Column(name = "organization_id", nullable = false, updatable = false)
    private UUID organizationId;

    @Column(name = "recipient_user_id")
    private UUID recipientUserId;

    @Column(name = "recipient_student_id")
    private UUID recipientStudentId;

    @Column(name = "recipient_name", nullable = false)
    private String recipientName;

    @Column(name = "recipient_contact")
    private String recipientContact;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MessageChannel channel;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_status", nullable = false)
    private DeliveryStatus deliveryStatus;

    @Column(name = "read_at")
    private Instant readAt;

    protected MessageRecipient() {
    }

    public MessageRecipient(UUID campaignId, UUID organizationId, UUID recipientUserId, UUID recipientStudentId,
                            String recipientName, String recipientContact, MessageChannel channel,
                            DeliveryStatus deliveryStatus) {
        this.campaignId = campaignId;
        this.organizationId = organizationId;
        this.recipientUserId = recipientUserId;
        this.recipientStudentId = recipientStudentId;
        this.recipientName = recipientName;
        this.recipientContact = recipientContact;
        this.channel = channel;
        this.deliveryStatus = deliveryStatus;
    }

    public void markRead() {
        if (this.readAt == null) {
            this.readAt = Instant.now();
        }
    }

    public UUID getCampaignId() { return campaignId; }
    public UUID getOrganizationId() { return organizationId; }
    public UUID getRecipientUserId() { return recipientUserId; }
    public UUID getRecipientStudentId() { return recipientStudentId; }
    public String getRecipientName() { return recipientName; }
    public String getRecipientContact() { return recipientContact; }
    public MessageChannel getChannel() { return channel; }
    public DeliveryStatus getDeliveryStatus() { return deliveryStatus; }
    public Instant getReadAt() { return readAt; }
}
