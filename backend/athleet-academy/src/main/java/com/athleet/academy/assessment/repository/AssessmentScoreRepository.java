package com.athleet.academy.assessment.repository;

import com.athleet.academy.assessment.domain.AssessmentScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface AssessmentScoreRepository extends JpaRepository<AssessmentScore, UUID> {

    List<AssessmentScore> findByAssessmentBatchId(UUID assessmentBatchId);

    List<AssessmentScore> findByAssessmentIdAndStudentIdIn(UUID assessmentId, Collection<UUID> studentIds);

    boolean existsByAssessmentId(UUID assessmentId);

    boolean existsByAssessmentBatchId(UUID assessmentBatchId);

    boolean existsByParameterId(UUID parameterId);

    @Query("""
            select count(s) > 0 from AssessmentScore s, AssessmentParameter p
            where s.parameterId = p.id and s.assessmentId = :assessmentId and p.testId = :testId
            """)
    boolean existsForTest(UUID assessmentId, UUID testId);

    @Query("select distinct s.optionLabel from AssessmentScore s where s.parameterId = :parameterId and s.optionLabel is not null")
    List<String> optionsInUse(UUID parameterId);

    /** Who has at least one value, as rows of [assessmentId, assessmentBatchId, studentId]. */
    @Query("""
            select distinct s.assessmentId, s.assessmentBatchId, s.studentId from AssessmentScore s
            where s.assessmentId in :assessmentIds and (s.numericValue is not null or s.optionLabel is not null)
            """)
    List<Object[]> assessedStudents(Collection<UUID> assessmentIds);

    /** A student's values from completed batches of this academy. */
    @Query("""
            select s from AssessmentScore s, AssessmentBatch b
            where s.assessmentBatchId = b.id and s.organizationId = :orgId and s.studentId = :studentId
              and b.status = com.athleet.academy.assessment.domain.ScoringStatus.COMPLETED
            """)
    List<AssessmentScore> completedForStudent(UUID orgId, UUID studentId);
}
