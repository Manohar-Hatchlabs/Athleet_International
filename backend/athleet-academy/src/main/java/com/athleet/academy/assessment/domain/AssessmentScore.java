package com.athleet.academy.assessment.domain;

import com.athleet.core.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

/** One student's result on one parameter: a number or a chosen option, with an optional comment. */
@Entity
@Table(name = "assessment_score")
public class AssessmentScore extends BaseEntity {

    @Column(name = "organization_id", nullable = false, updatable = false)
    private UUID organizationId;

    @Column(name = "assessment_id", nullable = false, updatable = false)
    private UUID assessmentId;

    @Column(name = "assessment_batch_id", nullable = false, updatable = false)
    private UUID assessmentBatchId;

    @Column(name = "student_id", nullable = false, updatable = false)
    private UUID studentId;

    @Column(name = "parameter_id", nullable = false, updatable = false)
    private UUID parameterId;

    @Column(name = "numeric_value", precision = 10, scale = 3)
    private BigDecimal numericValue;

    @Column(name = "option_label")
    private String optionLabel;

    private String comment;

    protected AssessmentScore() {
    }

    public AssessmentScore(AssessmentBatch batch, UUID organizationId, UUID studentId, UUID parameterId) {
        this.organizationId = organizationId;
        this.assessmentId = batch.getAssessmentId();
        this.assessmentBatchId = batch.getId();
        this.studentId = studentId;
        this.parameterId = parameterId;
    }

    public void set(BigDecimal numericValue, String optionLabel, String comment) {
        this.numericValue = numericValue;
        this.optionLabel = optionLabel;
        this.comment = comment;
    }

    public boolean hasValue() {
        return numericValue != null || optionLabel != null;
    }

    public UUID getAssessmentId() { return assessmentId; }
    public UUID getAssessmentBatchId() { return assessmentBatchId; }
    public UUID getStudentId() { return studentId; }
    public UUID getParameterId() { return parameterId; }
    public BigDecimal getNumericValue() { return numericValue; }
    public String getOptionLabel() { return optionLabel; }
    public String getComment() { return comment; }
}
