package com.athleet.fees.domain;

import com.athleet.core.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "fee_payment")
public class FeePayment extends BaseEntity {

    @Column(name = "organization_id", nullable = false, updatable = false)
    private UUID organizationId;

    @Column(name = "invoice_id", nullable = false, updatable = false)
    private UUID invoiceId;

    @Column(name = "student_id", nullable = false, updatable = false)
    private UUID studentId;

    @Column(name = "center_id", nullable = false)
    private UUID centerId;

    @Column(name = "receipt_number")
    private String receiptNumber;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_mode", nullable = false)
    private PaymentMode paymentMode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    @Column(name = "idempotency_key")
    private String idempotencyKey;

    @Column(name = "gateway_order_id")
    private String gatewayOrderId;

    @Column(name = "gateway_payment_id")
    private String gatewayPaymentId;

    @Column(name = "payment_link_url")
    private String paymentLinkUrl;

    @Column(name = "reference_no")
    private String referenceNo;

    @Column(name = "paid_at")
    private Instant paidAt;

    @Column(name = "recorded_by_user_id")
    private UUID recordedByUserId;

    private String notes;

    protected FeePayment() {
    }

    public FeePayment(UUID organizationId, UUID invoiceId, UUID studentId, UUID centerId,
                      BigDecimal amount, PaymentMode paymentMode, PaymentStatus status,
                      String idempotencyKey, String referenceNo, UUID recordedByUserId, String notes) {
        this.organizationId = organizationId;
        this.invoiceId = invoiceId;
        this.studentId = studentId;
        this.centerId = centerId;
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.paymentMode = paymentMode;
        this.status = status;
        this.idempotencyKey = idempotencyKey;
        this.referenceNo = referenceNo;
        this.recordedByUserId = recordedByUserId;
        this.notes = notes;
    }

    public void attachGatewayOrder(String orderId, String paymentLinkUrl) {
        this.gatewayOrderId = orderId;
        this.paymentLinkUrl = paymentLinkUrl;
    }

    public void markCompleted(String receiptNumber, String gatewayPaymentId) {
        this.status = PaymentStatus.COMPLETED;
        this.receiptNumber = receiptNumber;
        if (gatewayPaymentId != null) {
            this.gatewayPaymentId = gatewayPaymentId;
        }
        this.paidAt = Instant.now();
    }

    public void markFailed(String reasonNote) {
        this.status = PaymentStatus.FAILED;
        if (reasonNote != null && !reasonNote.isBlank()) {
            this.notes = reasonNote;
        }
    }

    public UUID getOrganizationId() { return organizationId; }
    public UUID getInvoiceId() { return invoiceId; }
    public UUID getStudentId() { return studentId; }
    public UUID getCenterId() { return centerId; }
    public String getReceiptNumber() { return receiptNumber; }
    public BigDecimal getAmount() { return amount; }
    public PaymentMode getPaymentMode() { return paymentMode; }
    public PaymentStatus getStatus() { return status; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public String getGatewayOrderId() { return gatewayOrderId; }
    public String getGatewayPaymentId() { return gatewayPaymentId; }
    public String getPaymentLinkUrl() { return paymentLinkUrl; }
    public String getReferenceNo() { return referenceNo; }
    public Instant getPaidAt() { return paidAt; }
    public UUID getRecordedByUserId() { return recordedByUserId; }
    public String getNotes() { return notes; }
}
