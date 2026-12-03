package com.athleet.academy.assessment.repository;

import com.athleet.academy.assessment.domain.Assessment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssessmentRepository extends JpaRepository<Assessment, UUID> {

    Optional<Assessment> findByIdAndOrganizationId(UUID id, UUID organizationId);

    List<Assessment> findByOrganizationIdAndIdIn(UUID organizationId, Collection<UUID> ids);

    /**
     * Newest first. With a class, only assessments one of its batches takes part in, and "open" or "done" is judged on
     * that class's batches alone.
     */
    @Query("""
            select a from Assessment a where a.organizationId = :orgId
              and (:search is null or lower(a.name) like :search escape '\\')
              and (:centerId is null or exists (select b.id from AssessmentBatch b
                     where b.assessmentId = a.id and b.centerId = :centerId))
              and (:onlyOpen = false or exists (select o.id from AssessmentBatch o
                     where o.assessmentId = a.id and (:centerId is null or o.centerId = :centerId)
                       and o.status = com.athleet.academy.assessment.domain.ScoringStatus.DRAFT))
              and (:onlyDone = false or not exists (select d.id from AssessmentBatch d
                     where d.assessmentId = a.id and (:centerId is null or d.centerId = :centerId)
                       and d.status = com.athleet.academy.assessment.domain.ScoringStatus.DRAFT))
            order by a.startDate desc, a.name, a.id
            """)
    Page<Assessment> search(UUID orgId, UUID centerId, String search, boolean onlyOpen, boolean onlyDone, Pageable pageable);

    /** Assessments with at least one completed batch (of the class, if one is given), newest first. */
    @Query("""
            select a from Assessment a where a.organizationId = :orgId
              and (:search is null or lower(a.name) like :search escape '\\')
              and exists (select b.id from AssessmentBatch b
                     where b.assessmentId = a.id and (:centerId is null or b.centerId = :centerId)
                       and b.status = com.athleet.academy.assessment.domain.ScoringStatus.COMPLETED)
            order by a.startDate desc, a.name, a.id
            """)
    Page<Assessment> reportable(UUID orgId, UUID centerId, String search, Pageable pageable);

    /** Assessments pinned to the home page that have a completed batch (of the class, if one is given). */
    @Query("""
            select a from Assessment a where a.organizationId = :orgId and a.showOnHome = true
              and exists (select b.id from AssessmentBatch b
                     where b.assessmentId = a.id and (:centerId is null or b.centerId = :centerId)
                       and b.status = com.athleet.academy.assessment.domain.ScoringStatus.COMPLETED)
            order by a.startDate desc, a.name, a.id
            """)
    List<Assessment> onHome(UUID orgId, UUID centerId, Pageable pageable);

    @Query("select count(a) > 0 from Assessment a where :testId member of a.testIds")
    boolean usesTest(UUID testId);
}
