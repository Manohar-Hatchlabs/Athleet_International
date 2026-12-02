package com.athleet.core.notification.repository;

import com.athleet.core.notification.domain.NotificationKey;
import com.athleet.core.notification.domain.NotificationSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationSettingRepository extends JpaRepository<NotificationSetting, UUID> {

    List<NotificationSetting> findByOrganizationId(UUID organizationId);

    Optional<NotificationSetting> findByOrganizationIdAndNotificationKey(UUID organizationId, NotificationKey key);
}
