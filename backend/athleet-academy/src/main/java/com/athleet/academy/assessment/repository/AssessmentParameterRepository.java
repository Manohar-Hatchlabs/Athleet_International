package com.athleet.academy.assessment.repository;

import com.athleet.academy.assessment.domain.AssessmentParameter;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssessmentParameterRepository extends JpaRepository<AssessmentParameter, UUID> {

    Optional<AssessmentParameter> findByIdAndTestIdAndOrganizationId(UUID id, UUID testId, UUID organizationId);

    @Query("""
            select p from AssessmentParameter p left join fetch p.options
            where p.testId = :testId and p.organizationId = :orgId
            order by p.displayOrder, p.createdAt
            """)
    List<AssessmentParameter> findForTest(UUID orgId, UUID testId);

    /** Locks the parameter while its benchmark bands are replaced, so two saves cannot interleave. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from AssessmentParameter p where p.id = :id and p.organizationId = :orgId")
    Optional<AssessmentParameter> lockForUpdate(UUID orgId, UUID id);

    boolean existsByTestIdAndNameIgnoreCase(UUID testId, String name);

    boolean existsByTestIdAndNameIgnoreCaseAndIdNot(UUID testId, String name, UUID id);

    long countByTestId(UUID testId);

    @Query("select coalesce(max(p.displayOrder), 0) from AssessmentParameter p where p.testId = :testId")
    int maxDisplayOrder(UUID testId);

    /** Parameter counts of several tests in one query: rows of [testId, count]. */
    @Query("select p.testId, count(p) from AssessmentParameter p where p.testId in :testIds group by p.testId")
    List<Object[]> countByTestIds(Collection<UUID> testIds);

    @Query("""
            select distinct p.area from AssessmentParameter p
            where p.organizationId = :orgId and (:search is null or lower(p.area) like :search escape '\\')
            order by p.area
            """)
    List<String> areas(UUID orgId, String search, Pageable pageable);

    /** How other parameters of the academy write this area, whatever its case; oldest first. */
    @Query("""
            select p.area from AssessmentParameter p
            where p.organizationId = :orgId and lower(p.area) = lower(:area) and p.id <> :exceptId
            order by p.createdAt, p.area
            """)
    List<String> spellingsOfArea(UUID orgId, String area, UUID exceptId, Pageable pageable);
}
