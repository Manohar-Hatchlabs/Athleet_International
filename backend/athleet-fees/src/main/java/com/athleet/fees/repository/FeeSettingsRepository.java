package com.athleet.fees.repository;

import com.athleet.fees.domain.FeeSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface FeeSettingsRepository extends JpaRepository<FeeSettings, UUID> {

    Optional<FeeSettings> findByOrganizationId(UUID organizationId);

    @Query(value = "select nextval('fee_number_seq')", nativeQuery = true)
    long nextNumber();
}
