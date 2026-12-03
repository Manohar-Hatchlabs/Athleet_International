package com.athleet.academy.assessment.domain;

import com.athleet.core.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** A batch taking part in an assessment, and the state of its score sheet. */
@Entity
@Table(name = "assessment_batch")
public class AssessmentBatch extends BaseEntity {

    @Column(name = "organization_id", nullable = false, updatable = false)
    private UUID organizationId;

    @Column(name = "assessment_id", nullable = false, updatable = false)
    private UUID assessmentId;

    @Column(name = "batch_id", nullable = false, updatable = false)
    private UUID batchId;

    @Column(name = "center_id", nullable = false, updatable = false)
    private UUID centerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScoringStatus status = ScoringStatus.DRAFT;

    @Column(name = "assessed_on")
    private LocalDate assessedOn;

    @Column(name = "saved_at")
    private Instant savedAt;

    @Column(name = "saved_by_user_id")
    private UUID savedByUserId;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "completed_by_user_id")
    private UUID completedByUserId;

    @Column(name = "reopen_reason")
    private String reopenReason;

    protected AssessmentBatch() {
    }

    public AssessmentBatch(UUID organizationId, UUID assessmentId, UUID batchId, UUID centerId) {
        this.organizationId = organizationId;
        this.assessmentId = assessmentId;
        this.batchId = batchId;
        this.centerId = centerId;
    }

    /** Also changes the row on every save, so the version moves even when only scores changed. */
    public void saved(LocalDate assessedOn, UUID userId, Instant now) {
        this.assessedOn = assessedOn;
        this.savedByUserId = userId;
        this.savedAt = now;
    }

    public void complete(UUID userId, Instant now) {
        status = ScoringStatus.COMPLETED;
        completedByUserId = userId;
        completedAt = now;
        reopenReason = null;
    }

    public void reopen(String reason) {
        status = ScoringStatus.DRAFT;
        completedByUserId = null;
        completedAt = null;
        reopenReason = reason;
    }

    public UUID getAssessmentId() { return assessmentId; }
    public UUID getBatchId() { return batchId; }
    public UUID getCenterId() { return centerId; }
    public ScoringStatus getStatus() { return status; }
    public LocalDate getAssessedOn() { return assessedOn; }
    public Instant getSavedAt() { return savedAt; }
    public String getReopenReason() { return reopenReason; }
}
