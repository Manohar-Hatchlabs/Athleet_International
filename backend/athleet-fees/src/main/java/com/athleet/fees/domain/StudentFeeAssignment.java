package com.athleet.fees.domain;

import com.athleet.core.common.error.BusinessRuleException;
import com.athleet.core.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "student_fee_assignment")
public class StudentFeeAssignment extends BaseEntity {

    @Column(name = "organization_id", nullable = false, updatable = false)
    private UUID organizationId;

    @Column(name = "student_id", nullable = false, updatable = false)
    private UUID studentId;

    @Column(name = "center_id", nullable = false)
    private UUID centerId;

    @Column(name = "fee_plan_id", nullable = false)
    private UUID feePlanId;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "next_due_date", nullable = false)
    private LocalDate nextDueDate;

    @Column(name = "total_sessions")
    private Integer totalSessions;

    @Column(name = "used_sessions", nullable = false)
    private int usedSessions = 0;

    @Column(name = "emi_installments", nullable = false)
    private int emiInstallments = 1;

    @Column(name = "custom_amount", precision = 12, scale = 2)
    private BigDecimal customAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssignmentStatus status = AssignmentStatus.ACTIVE;

    protected StudentFeeAssignment() {
    }

    public StudentFeeAssignment(UUID organizationId, UUID studentId, UUID centerId, UUID feePlanId,
                                LocalDate startDate, LocalDate nextDueDate, Integer totalSessions,
                                int emiInstallments, BigDecimal customAmount) {
        this.organizationId = organizationId;
        this.studentId = studentId;
        this.centerId = centerId;
        this.feePlanId = feePlanId;
        this.startDate = startDate;
        this.nextDueDate = nextDueDate;
        this.totalSessions = totalSessions;
        this.emiInstallments = emiInstallments;
        this.customAmount = customAmount == null ? null : customAmount.setScale(2, RoundingMode.HALF_UP);
    }

    public void consumeSessions(int count) {
        if (totalSessions == null) {
            throw new BusinessRuleException("NOT_SESSION_PLAN", "This fee assignment is not session-based.");
        }
        if (count <= 0 || usedSessions + count > totalSessions) {
            throw new BusinessRuleException("INSUFFICIENT_SESSIONS", "Not enough remaining sessions in this pack.");
        }
        this.usedSessions += count;
        if (this.usedSessions >= this.totalSessions) {
            this.status = AssignmentStatus.COMPLETED;
        }
    }

    public Integer remainingSessions() {
        return totalSessions == null ? null : Math.max(0, totalSessions - usedSessions);
    }

    public void setStatus(AssignmentStatus status) {
        this.status = status;
    }

    public UUID getOrganizationId() { return organizationId; }
    public UUID getStudentId() { return studentId; }
    public UUID getCenterId() { return centerId; }
    public UUID getFeePlanId() { return feePlanId; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getNextDueDate() { return nextDueDate; }
    public Integer getTotalSessions() { return totalSessions; }
    public int getUsedSessions() { return usedSessions; }
    public int getEmiInstallments() { return emiInstallments; }
    public BigDecimal getCustomAmount() { return customAmount; }
    public AssignmentStatus getStatus() { return status; }
}
