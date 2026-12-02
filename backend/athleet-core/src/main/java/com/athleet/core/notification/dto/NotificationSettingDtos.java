package com.athleet.core.notification.dto;

import com.athleet.core.notification.domain.NotificationKey;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class NotificationSettingDtos {

    private NotificationSettingDtos() {
    }

    public record NotificationSettingResponse(
            NotificationKey key,
            String label,
            String description,
            boolean enabled,
            boolean emailEnabled,
            boolean smsEnabled,
            String messageText) {
    }

    public record NotificationSettingItemRequest(
            @NotNull NotificationKey key,
            boolean enabled,
            boolean emailEnabled,
            boolean smsEnabled,
            @NotBlank @Size(max = 2000) String messageText) {
    }

    public record UpdateNotificationSettingsRequest(
            @NotEmpty @Size(max = 20) List<@Valid NotificationSettingItemRequest> items) {
    }
}
