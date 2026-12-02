package com.athleet.core.notification.web;

import com.athleet.core.notification.dto.NotificationSettingDtos.NotificationSettingResponse;
import com.athleet.core.notification.dto.NotificationSettingDtos.UpdateNotificationSettingsRequest;
import com.athleet.core.notification.service.NotificationSettingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orgs/{orgId}/settings/notifications")
@Tag(name = "Notification Settings")
public class NotificationSettingController {

    private final NotificationSettingService service;

    public NotificationSettingController(NotificationSettingService service) {
        this.service = service;
    }

    @Operation(summary = "List the 13 notification toggles and message templates for an organization")
    @GetMapping
    public List<NotificationSettingResponse> list(@PathVariable UUID orgId) {
        return service.list(orgId);
    }

    @Operation(summary = "Update notification toggles and message templates for an organization")
    @PutMapping
    public List<NotificationSettingResponse> update(@PathVariable UUID orgId,
                                                    @Valid @RequestBody UpdateNotificationSettingsRequest req) {
        return service.update(orgId, req);
    }
}
