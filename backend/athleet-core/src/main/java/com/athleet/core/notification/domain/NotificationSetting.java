package com.athleet.core.notification.domain;

import com.athleet.core.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "notification_setting")
public class NotificationSetting extends BaseEntity {

    @Column(name = "organization_id", nullable = false, updatable = false)
    private UUID organizationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "notification_key", nullable = false, updatable = false)
    private NotificationKey notificationKey;

    @Column(nullable = false)
    private boolean enabled;

    @Column(name = "email_enabled", nullable = false)
    private boolean emailEnabled;

    @Column(name = "sms_enabled", nullable = false)
    private boolean smsEnabled;

    @Column(name = "message_text", nullable = false)
    private String messageText;

    protected NotificationSetting() {
    }

    public NotificationSetting(UUID organizationId, NotificationKey key) {
        this.organizationId = organizationId;
        this.notificationKey = key;
        this.enabled = key.defaultEnabled();
        this.emailEnabled = key.defaultEmailEnabled();
        this.smsEnabled = key.defaultSmsEnabled();
        this.messageText = key.defaultMessageText();
    }

    public void update(boolean enabled, boolean emailEnabled, boolean smsEnabled, String messageText) {
        this.enabled = enabled;
        this.emailEnabled = emailEnabled;
        this.smsEnabled = smsEnabled;
        this.messageText = messageText;
    }

    public UUID getOrganizationId() { return organizationId; }
    public NotificationKey getNotificationKey() { return notificationKey; }
    public boolean isEnabled() { return enabled; }
    public boolean isEmailEnabled() { return emailEnabled; }
    public boolean isSmsEnabled() { return smsEnabled; }
    public String getMessageText() { return messageText; }
}
