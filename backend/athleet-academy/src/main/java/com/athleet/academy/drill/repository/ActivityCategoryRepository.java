package com.athleet.academy.drill.repository;

import com.athleet.academy.drill.domain.ActivityCategory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ActivityCategoryRepository extends JpaRepository<ActivityCategory, UUID> {

    Optional<ActivityCategory> findByIdAndOrganizationId(UUID id, UUID organizationId);

    /** An academy has at most a few hundred categories, so the tree is always read whole. */
    List<ActivityCategory> findByOrganizationIdOrderByNameAsc(UUID organizationId);

    /** The tree, held until commit, so two moves at once cannot put two categories under each other. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from ActivityCategory c where c.organizationId = :orgId")
    List<ActivityCategory> lockAll(UUID orgId);
}
