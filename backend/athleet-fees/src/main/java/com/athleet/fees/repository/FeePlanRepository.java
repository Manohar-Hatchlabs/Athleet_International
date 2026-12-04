package com.athleet.fees.repository;

import com.athleet.fees.domain.FeePlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FeePlanRepository extends JpaRepository<FeePlan, UUID> {

    List<FeePlan> findByOrganizationIdOrderByNameAsc(UUID organizationId);

    List<FeePlan> findByOrganizationIdAndActiveTrueOrderByNameAsc(UUID organizationId);

    Optional<FeePlan> findByIdAndOrganizationId(UUID id, UUID organizationId);

    boolean existsByOrganizationIdAndNameIgnoreCase(UUID organizationId, String name);

    boolean existsByOrganizationIdAndNameIgnoreCaseAndIdNot(UUID organizationId, String name, UUID id);
}
