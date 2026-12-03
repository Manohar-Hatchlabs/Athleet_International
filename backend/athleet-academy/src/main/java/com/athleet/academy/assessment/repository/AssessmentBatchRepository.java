package com.athleet.academy.assessment.repository;

import com.athleet.academy.assessment.domain.AssessmentBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssessmentBatchRepository extends JpaRepository<AssessmentBatch, UUID> {

    List<AssessmentBatch> findByAssessmentId(UUID assessmentId);

    List<AssessmentBatch> findByAssessmentIdIn(Collection<UUID> assessmentIds);

    Optional<AssessmentBatch> findByAssessmentIdAndBatchId(UUID assessmentId, UUID batchId);
}
