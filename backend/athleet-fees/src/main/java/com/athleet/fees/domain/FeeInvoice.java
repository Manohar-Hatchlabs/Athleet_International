package com.athleet.fees.domain;

import com.athleet.core.common.error.BusinessRuleException;
import com.athleet.core.common.error.InvalidTransitionException;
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
@Table(name = "fee_invoice")
public class FeeInvoice extends BaseEntity {

    @Column(name = "organization_id", nullable = false, updatable = false)
    private UUID organizationId;

    @Column(name = "student_id", nullable = false, updatable = false)
    private UUID studentId;

    @Column(name = "center_id", nullable = false)
    private UUID centerId;

    @Column(name = "assignment_id")
    private UUID assignmentId;

    @Column(name = "invoice_number", nullable = false, updatable = false)
    private String invoiceNumber;

    @Column(name = "financial_year", nullable = false, updatable = false)
    private String financialYear;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_type", nullable = false)
    private OrderType orderType;

    @Column(nullable = false)
    private String description;

    @Column(name = "base_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal baseAmount;

    @Column(name = "discount_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal discountAmount;

    @Column(name = "tax_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal taxAmount;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "paid_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal paidAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    @Column(name = "waived_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal waivedAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "extended_due_date")
    private LocalDate extendedDueDate;

    @Column(name = "extension_reason")
    private String extensionReason;

    @Column(name = "exemption_reason")
    private String exemptionReason;

    @Column(name = "write_off_reason")
    private String writeOffReason;

    @Column(name = "installment_no", nullable = false)
    private int installmentNo = 1;

    @Column(name = "installment_total", nullable = false)
    private int installmentTotal = 1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InvoiceStatus status = InvoiceStatus.DUE;

    protected FeeInvoice() {
    }

    public FeeInvoice(UUID organizationId, UUID studentId, UUID centerId, UUID assignmentId,
                      String invoiceNumber, String financialYear, OrderType orderType, String description,
                      BigDecimal baseAmount, BigDecimal discountAmount, BigDecimal taxAmount, BigDecimal totalAmount,
                      LocalDate dueDate, int installmentNo, int installmentTotal) {
        this.organizationId = organizationId;
        this.studentId = studentId;
        this.centerId = centerId;
        this.assignmentId = assignmentId;
        this.invoiceNumber = invoiceNumber;
        this.financialYear = financialYear;
        this.orderType = orderType;
        this.description = description;
        this.baseAmount = baseAmount.setScale(2, RoundingMode.HALF_UP);
        this.discountAmount = discountAmount.setScale(2, RoundingMode.HALF_UP);
        this.taxAmount = taxAmount.setScale(2, RoundingMode.HALF_UP);
        this.totalAmount = totalAmount.setScale(2, RoundingMode.HALF_UP);
        this.dueDate = dueDate;
        this.installmentNo = installmentNo;
        this.installmentTotal = installmentTotal;
        this.status = totalAmount.compareTo(BigDecimal.ZERO) == 0 ? InvoiceStatus.PAID : InvoiceStatus.DUE;
    }

    public BigDecimal balanceDue() {
        BigDecimal rem = totalAmount.subtract(paidAmount).subtract(waivedAmount);
        return rem.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : rem;
    }

    public void applyPayment(BigDecimal amount, boolean partialAllowed) {
        ensureCollectible();
        BigDecimal scaled = amount.setScale(2, RoundingMode.HALF_UP);
        if (scaled.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("INVALID_AMOUNT", "Payment amount must be positive.");
        }
        BigDecimal balance = balanceDue();
        if (scaled.compareTo(balance) > 0) {
            throw new BusinessRuleException("OVERPAYMENT", "Payment amount exceeds the remaining balance.");
        }
        if (!partialAllowed && scaled.compareTo(balance) < 0) {
            throw new BusinessRuleException("PARTIAL_PAYMENT_DISABLED", "Partial payments are disabled for this organization.");
        }
        this.paidAmount = this.paidAmount.add(scaled);
        this.status = balanceDue().compareTo(BigDecimal.ZERO) == 0 ? InvoiceStatus.PAID : InvoiceStatus.PARTIALLY_PAID;
    }

    public void extendDueDate(LocalDate newDate, String reason) {
        ensureCollectible();
        LocalDate effective = effectiveDueDate();
        if (!newDate.isAfter(effective)) {
            throw new BusinessRuleException("INVALID_EXTENSION_DATE", "Extended due date must be after current due date.");
        }
        this.extendedDueDate = newDate;
        this.extensionReason = reason;
        if (this.status == InvoiceStatus.OVERDUE) {
            this.status = this.paidAmount.compareTo(BigDecimal.ZERO) > 0 ? InvoiceStatus.PARTIALLY_PAID : InvoiceStatus.DUE;
        }
    }

    public void applyExemption(BigDecimal waiveAmount, String reason) {
        ensureCollectible();
        BigDecimal scaled = waiveAmount.setScale(2, RoundingMode.HALF_UP);
        if (scaled.compareTo(BigDecimal.ZERO) <= 0 || scaled.compareTo(balanceDue()) > 0) {
            throw new BusinessRuleException("INVALID_EXEMPTION", "Exemption amount must be between 0.01 and remaining balance.");
        }
        this.waivedAmount = this.waivedAmount.add(scaled);
        this.exemptionReason = reason;
        if (balanceDue().compareTo(BigDecimal.ZERO) == 0) {
            this.status = this.paidAmount.compareTo(BigDecimal.ZERO) > 0 ? InvoiceStatus.PAID : InvoiceStatus.WAIVED;
        }
    }

    public void writeOff(String reason) {
        ensureCollectible();
        this.writeOffReason = reason;
        this.status = InvoiceStatus.WRITTEN_OFF;
    }

    public void revertWriteOff() {
        if (this.status != InvoiceStatus.WRITTEN_OFF) {
            throw new InvalidTransitionException("Only written-off invoices can be reverted.");
        }
        this.writeOffReason = null;
        this.status = this.paidAmount.compareTo(BigDecimal.ZERO) > 0 ? InvoiceStatus.PARTIALLY_PAID : InvoiceStatus.DUE;
    }

    public void cancel() {
        if (this.paidAmount.compareTo(BigDecimal.ZERO) > 0) {
            throw new InvalidTransitionException("Cannot cancel an invoice that already has payments.");
        }
        if (this.status == InvoiceStatus.CANCELLED || this.status == InvoiceStatus.PAID) {
            throw new InvalidTransitionException("Invoice cannot be cancelled in status " + this.status);
        }
        this.status = InvoiceStatus.CANCELLED;
    }

    public LocalDate effectiveDueDate() {
        return extendedDueDate != null ? extendedDueDate : dueDate;
    }

    private void ensureCollectible() {
        if (status != InvoiceStatus.DUE && status != InvoiceStatus.PARTIALLY_PAID && status != InvoiceStatus.OVERDUE) {
            throw new InvalidTransitionException("Invoice is not collectible in status " + status);
        }
    }

    public UUID getOrganizationId() { return organizationId; }
    public UUID getStudentId() { return studentId; }
    public UUID getCenterId() { return centerId; }
    public UUID getAssignmentId() { return assignmentId; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public String getFinancialYear() { return financialYear; }
    public OrderType getOrderType() { return orderType; }
    public String getDescription() { return description; }
    public BigDecimal getBaseAmount() { return baseAmount; }
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public BigDecimal getTaxAmount() { return taxAmount; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public BigDecimal getPaidAmount() { return paidAmount; }
    public BigDecimal getWaivedAmount() { return waivedAmount; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getExtendedDueDate() { return extendedDueDate; }
    public String getExtensionReason() { return extensionReason; }
    public String getExemptionReason() { return exemptionReason; }
    public String getWriteOffReason() { return writeOffReason; }
    public int getInstallmentNo() { return installmentNo; }
    public int getInstallmentTotal() { return installmentTotal; }
    public InvoiceStatus getStatus() { return status; }
}
