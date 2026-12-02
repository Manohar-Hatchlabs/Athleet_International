package com.athleet.core.notification.service;

import com.athleet.core.audit.service.AuditService;
import com.athleet.core.iam.domain.AccessLevel;
import com.athleet.core.iam.domain.AppModule;
import com.athleet.core.iam.service.AccessService;
import com.athleet.core.iam.service.OrgAccess;
import com.athleet.core.notification.domain.NotificationKey;
import com.athleet.core.notification.domain.NotificationSetting;
import com.athleet.core.notification.dto.NotificationSettingDtos.NotificationSettingItemRequest;
import com.athleet.core.notification.dto.NotificationSettingDtos.NotificationSettingResponse;
import com.athleet.core.notification.dto.NotificationSettingDtos.UpdateNotificationSettingsRequest;
import com.athleet.core.notification.repository.NotificationSettingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class NotificationSettingService {

    private final AccessService access;
    private final NotificationSettingRepository repository;
    private final AuditService audit;

    public NotificationSettingService(AccessService access, NotificationSettingRepository repository, AuditService audit) {
        this.access = access;
        this.repository = repository;
        this.audit = audit;
    }

    @Transactional
    public List<NotificationSettingResponse> list(UUID orgId) {
        access.require(orgId, AppModule.SETTINGS, AccessLevel.VIEW);
        return loadOrSeed(orgId).stream().map(NotificationSettingService::toDto).toList();
    }

    @Transactional
    public List<NotificationSettingResponse> update(UUID orgId, UpdateNotificationSettingsRequest req) {
        OrgAccess a = access.require(orgId, AppModule.SETTINGS, AccessLevel.MANAGE);
        Map<NotificationKey, NotificationSetting> byKey = mapByKey(loadOrSeed(orgId));
        for (NotificationSettingItemRequest item : req.items()) {
            NotificationSetting setting = byKey.get(item.key());
            setting.update(item.enabled(), item.emailEnabled(), item.smsEnabled(), item.messageText().trim());
        }
        repository.saveAll(byKey.values());
        audit.record(orgId, a.userId(), "NOTIFICATION_SETTINGS", orgId, "UPDATE",
                "Updated " + req.items().size() + " notification settings");
        return orderedList(byKey).stream().map(NotificationSettingService::toDto).toList();
    }

    @Transactional(readOnly = true)
    public NotificationSetting getOrDefault(UUID orgId, NotificationKey key) {
        return repository.findByOrganizationIdAndNotificationKey(orgId, key)
                .orElseGet(() -> new NotificationSetting(orgId, key));
    }

    private List<NotificationSetting> loadOrSeed(UUID orgId) {
        Map<NotificationKey, NotificationSetting> byKey = mapByKey(repository.findByOrganizationId(orgId));
        List<NotificationSetting> missing = new ArrayList<>();
        for (NotificationKey key : NotificationKey.values()) {
            if (!byKey.containsKey(key)) {
                NotificationSetting created = new NotificationSetting(orgId, key);
                byKey.put(key, created);
                missing.add(created);
            }
        }
        if (!missing.isEmpty()) {
            repository.saveAll(missing);
        }
        return orderedList(byKey);
    }

    private static Map<NotificationKey, NotificationSetting> mapByKey(List<NotificationSetting> list) {
        Map<NotificationKey, NotificationSetting> map = new EnumMap<>(NotificationKey.class);
        for (NotificationSetting s : list) {
            map.put(s.getNotificationKey(), s);
        }
        return map;
    }

    private static List<NotificationSetting> orderedList(Map<NotificationKey, NotificationSetting> byKey) {
        List<NotificationSetting> result = new ArrayList<>(NotificationKey.values().length);
        for (NotificationKey key : NotificationKey.values()) {
            result.add(byKey.get(key));
        }
        return result;
    }

    private static NotificationSettingResponse toDto(NotificationSetting s) {
        NotificationKey k = s.getNotificationKey();
        return new NotificationSettingResponse(
                k, k.label(), k.description(),
                s.isEnabled(), s.isEmailEnabled(), s.isSmsEnabled(), s.getMessageText());
    }
}
