package com.athleet.academy.assessment.repository;

import com.athleet.academy.assessment.domain.AssessmentTest;
import com.athleet.academy.assessment.domain.TestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface AssessmentTestRepository extends JpaRepository<AssessmentTest, UUID> {

    Optional<AssessmentTest> findByIdAndOrganizationId(UUID id, UUID organizationId);

    boolean existsByOrganizationIdAndNameIgnoreCase(UUID organizationId, String name);

    boolean existsByOrganizationIdAndNameIgnoreCaseAndIdNot(UUID organizationId, String name, UUID id);

    List<AssessmentTest> findByOrganizationIdAndIdIn(UUID organizationId, Collection<UUID> ids);

    /** Rows of id and name, for pickers. */
    @Query("select t.id, t.name from AssessmentTest t where t.organizationId = :orgId order by t.name, t.createdAt")
    List<Object[]> names(UUID orgId, Pageable limit);

    @Query("select lower(t.name) from AssessmentTest t where t.organizationId = :orgId")
    Set<String> lowerNames(UUID orgId);

    @Query("""
            select t from AssessmentTest t where t.organizationId = :orgId
              and (:status is null or t.status = :status)
              and (:search is null or lower(t.name) like :search escape '\\')
            order by t.name, t.createdAt
            """)
    Page<AssessmentTest> search(UUID orgId, TestStatus status, String search, Pageable pageable);
}
