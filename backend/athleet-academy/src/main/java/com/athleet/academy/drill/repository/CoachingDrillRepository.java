package com.athleet.academy.drill.repository;

import com.athleet.academy.drill.domain.CoachingDrill;
import com.athleet.academy.drill.domain.DrillStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface CoachingDrillRepository extends JpaRepository<CoachingDrill, UUID> {

    Optional<CoachingDrill> findByIdAndOrganizationId(UUID id, UUID organizationId);

    List<CoachingDrill> findByOrganizationIdAndIdIn(UUID organizationId, Collection<UUID> ids);

    boolean existsByOrganizationIdAndNameIgnoreCase(UUID organizationId, String name);

    boolean existsByOrganizationIdAndNameIgnoreCaseAndIdNot(UUID organizationId, String name, UUID id);

    boolean existsByCategoryId(UUID categoryId);

    /** @param anyCategory true to ignore {@code categoryIds}, which must still hold at least one value */
    @Query("""
            select d from CoachingDrill d where d.organizationId = :orgId
              and (:status is null or d.status = :status)
              and (:anyCategory = true or d.categoryId in :categoryIds)
              and (:search is null or lower(d.name) like :search escape '\\'
                   or lower(d.objective) like :search escape '\\')
            order by d.name, d.createdAt
            """)
    Page<CoachingDrill> search(UUID orgId, DrillStatus status, boolean anyCategory, Collection<UUID> categoryIds,
                               String search, Pageable pageable);

    /** Rows of category id and number of drills in it. */
    @Query("""
            select d.categoryId, count(d) from CoachingDrill d
            where d.organizationId = :orgId and d.categoryId is not null
            group by d.categoryId
            """)
    List<Object[]> countByCategory(UUID orgId);

    /** Rows of id and name, for pickers. */
    @Query("select d.id, d.name from CoachingDrill d where d.organizationId = :orgId order by d.name, d.createdAt")
    List<Object[]> names(UUID orgId, Pageable limit);

    @Query("select lower(d.name) from CoachingDrill d where d.organizationId = :orgId")
    Set<String> lowerNames(UUID orgId);
}
