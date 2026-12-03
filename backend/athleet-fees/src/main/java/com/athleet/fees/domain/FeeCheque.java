package com.athleet.fees.domain;

import com.athleet.core.common.error.InvalidTransitionException;
import com.athleet.core.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "fee_cheque")
public class FeeCheque extends BaseEntity {

    @Column(name = "organization_id", nullable = false, updatable = false)
    private UUID organizationId;

    @Column(name = "payment_id", nullable = false, updatable = false)
    private UUID paymentId;

    @Column(name = "invoice_id", nullable = false, updatable = false)
    private UUID invoiceId;

    @Column(name = "student_id", nullable = false, updatable = false)
    private UUID studentId;

    @Column(name = "center_id", nullable = false)
    private UUID centerId;

    @Column(name = "cheque_number", nullable = false)
    private String chequeNumber;

    @Column(name = "bank_name", nullable = false)
    private String bankName;

    @Column(name = "branch_name")
    private String branchName;

    @Column(name = "cheque_date", nullable = false)
    private LocalDate chequeDate;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ChequeStatus status = ChequeStatus.PENDING;

    @Column(name = "cleared_at")
    private Instant clearedAt;

    @Column(name = "bounce_reason")
    private String bounceReason;

    protected FeeCheque() {
    }

    public FeeCheque(UUID organizationId, UUID paymentId, UUID invoiceId, UUID studentId, UUID centerId,
                     String chequeNumber, String bankName, String branchName, LocalDate chequeDate, BigDecimal amount) {
        this.organizationId = organizationId;
        this.paymentId = paymentId;
        this.invoiceId = invoiceId;
        this.studentId = studentId;
        this.centerId = centerId;
        this.chequeNumber = chequeNumber;
        this.bankName = bankName;
        this.branchName = branchName;
        this.chequeDate = chequeDate;
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
    }

    public void deposit() {
        if (status != ChequeStatus.PENDING) {
            throw new InvalidTransitionException("Only pending cheques can be marked deposited.");
        }
        this.status = ChequeStatus.DEPOSITED;
    }

    public void clear() {
        if (status != ChequeStatus.PENDING && status != ChequeStatus.DEPOSITED) {
            throw new InvalidTransitionException("Only pending or deposited cheques can be cleared.");
        }
        this.status = ChequeStatus.CLEARED;
        this.clearedAt = Instant.now();
    }

    public void bounce(String reason) {
        if (status != ChequeStatus.PENDING && status != ChequeStatus.DEPOSITED) {
            throw new InvalidTransitionException("Only pending or deposited cheques can be marked bounced.");
        }
        this.status = ChequeStatus.BOUNCED;
        this.bounceReason = reason;
    }

    public void cancel() {
        if (status != ChequeStatus.PENDING) {
            throw new InvalidTransitionException("Only pending cheques can be cancelled.");
        }
        this.status = ChequeStatus.CANCELLED;
    }

    public UUID getOrganizationId() { return organizationId; }
    public UUID getPaymentId() { return paymentId; }
    public UUID getInvoiceId() { return invoiceId; }
    public UUID getStudentId() { return studentId; }
    public UUID getCenterId() { return centerId; }
    public String getChequeNumber() { return chequeNumber; }
    public String getBankName() { return bankName; }
    public String getBranchName() { return branchName; }
    public LocalDate getChequeDate() { return chequeDate; }
    public BigDecimal getAmount() { return amount; }
    public ChequeStatus getStatus() { return status; }
    public Instant getClearedAt() { return clearedAt; }
    public String getBounceReason() { return bounceReason; }
}
