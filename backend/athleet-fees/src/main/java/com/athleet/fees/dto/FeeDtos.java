package com.athleet.fees.dto;

import com.athleet.fees.domain.AssignmentStatus;
import com.athleet.fees.domain.BillingCycle;
import com.athleet.fees.domain.ChequeStatus;
import com.athleet.fees.domain.InvoiceStatus;
import com.athleet.fees.domain.OrderType;
import com.athleet.fees.domain.PaymentMode;
import com.athleet.fees.domain.PaymentStatus;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class FeeDtos {

    private FeeDtos() {
    }

    public record FeeSettingsRequest(
            boolean onlinePaymentsEnabled,
            boolean partialPaymentsAllowed,
            boolean taxEnabled,
            @NotBlank @Size(max = 30) String taxName,
            @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal taxPercent,
            boolean taxInclusive,
            @Size(max = 30) String gstin,
            @NotBlank @Size(max = 20) @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "alphanumeric, - or _ only") String invoicePrefix,
            @NotBlank @Size(max = 20) @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "alphanumeric, - or _ only") String receiptPrefix,
            @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal revenueSharePercent) {
    }

    public record FeeSettingsResponse(
            boolean onlinePaymentsEnabled,
            boolean partialPaymentsAllowed,
            boolean taxEnabled,
            String taxName,
            BigDecimal taxPercent,
            boolean taxInclusive,
            String gstin,
            String invoicePrefix,
            String receiptPrefix,
            BigDecimal revenueSharePercent,
            String paymentProvider) {
    }

    public record FeePlanRequest(
            @NotBlank @Size(max = 150) String name,
            @Size(max = 500) String description,
            @NotNull BillingCycle billingCycle,
            @NotNull @DecimalMin("0.00") @DecimalMax("9999999.99") BigDecimal amount,
            @Min(1) @Max(1000) Integer sessionCount,
            boolean taxApplicable,
            boolean active) {
    }

    public record FeePlanResponse(
            UUID id,
            String name,
            String description,
            BillingCycle billingCycle,
            BigDecimal amount,
            Integer sessionCount,
            String currency,
            boolean taxApplicable,
            boolean active) {
    }

    public record AssignFeePlanRequest(
            @NotNull UUID studentId,
            @NotNull UUID feePlanId,
            @NotNull LocalDate startDate,
            @Min(1) @Max(24) int emiInstallments,
            @DecimalMin("0.00") @DecimalMax("9999999.99") BigDecimal customAmount,
            @DecimalMin("0.00") @DecimalMax("9999999.99") BigDecimal discountAmount) {
    }

    public record StudentFeeAssignmentResponse(
            UUID id,
            UUID studentId,
            String studentName,
            UUID centerId,
            UUID feePlanId,
            String feePlanName,
            BillingCycle billingCycle,
            LocalDate startDate,
            LocalDate nextDueDate,
            Integer totalSessions,
            int usedSessions,
            Integer remainingSessions,
            int emiInstallments,
            BigDecimal customAmount,
            AssignmentStatus status) {
    }

    public record CreateInvoiceRequest(
            @NotNull UUID studentId,
            @NotNull OrderType orderType,
            @NotBlank @Size(max = 300) String description,
            @NotNull @DecimalMin("0.00") @DecimalMax("9999999.99") BigDecimal baseAmount,
            @DecimalMin("0.00") @DecimalMax("9999999.99") BigDecimal discountAmount,
            boolean taxApplicable,
            @NotNull LocalDate dueDate) {
    }

    public record InvoiceResponse(
            UUID id,
            UUID studentId,
            String studentName,
            long studentNo,
            UUID centerId,
            String centerName,
            UUID assignmentId,
            String invoiceNumber,
            String financialYear,
            OrderType orderType,
            String description,
            BigDecimal baseAmount,
            BigDecimal discountAmount,
            BigDecimal taxAmount,
            BigDecimal totalAmount,
            BigDecimal paidAmount,
            BigDecimal waivedAmount,
            BigDecimal balanceDue,
            LocalDate dueDate,
            LocalDate extendedDueDate,
            String extensionReason,
            String exemptionReason,
            String writeOffReason,
            int installmentNo,
            int installmentTotal,
            InvoiceStatus status,
            Instant createdAt) {
    }

    public record ExtendDueDateRequest(
            @NotNull LocalDate newDueDate,
            @NotBlank @Size(max = 300) String reason) {
    }

    public record ExemptionRequest(
            @NotNull @DecimalMin("0.01") @DecimalMax("9999999.99") BigDecimal waiveAmount,
            @NotBlank @Size(max = 300) String reason) {
    }

    public record ReasonRequest(@NotBlank @Size(max = 300) String reason) {
    }

    public record ManualPaymentRequest(
            @NotNull UUID invoiceId,
            @NotNull @DecimalMin("0.01") @DecimalMax("9999999.99") BigDecimal amount,
            @NotNull PaymentMode paymentMode,
            @Size(max = 100) String idempotencyKey,
            @Size(max = 100) String referenceNo,
            @Size(max = 500) String notes,
            @Size(max = 50) String chequeNumber,
            @Size(max = 120) String bankName,
            @Size(max = 120) String branchName,
            LocalDate chequeDate) {
    }

    public record OnlineOrderRequest(
            @NotNull UUID invoiceId,
            @NotNull @DecimalMin("0.01") @DecimalMax("9999999.99") BigDecimal amount,
            @Size(max = 100) String idempotencyKey) {
    }

    public record OnlineOrderResponse(
            UUID paymentId,
            String orderId,
            String paymentLinkUrl,
            String keyId,
            BigDecimal amount,
            String currency,
            String provider) {
    }

    public record VerifyOnlinePaymentRequest(
            @NotNull UUID paymentId,
            @NotBlank @Size(max = 100) String gatewayPaymentId,
            @NotBlank @Size(max = 200) String signature) {
    }

    public record PaymentResponse(
            UUID id,
            UUID invoiceId,
            String invoiceNumber,
            UUID studentId,
            String studentName,
            UUID centerId,
            String receiptNumber,
            BigDecimal amount,
            PaymentMode paymentMode,
            PaymentStatus status,
            String gatewayOrderId,
            String gatewayPaymentId,
            String paymentLinkUrl,
            String referenceNo,
            Instant paidAt,
            String notes,
            Instant createdAt) {
    }

    public record ReceiptResponse(
            UUID paymentId,
            String receiptNumber,
            String invoiceNumber,
            String financialYear,
            String organizationName,
            String gstin,
            String studentName,
            long studentNo,
            String centerName,
            String description,
            BigDecimal baseAmount,
            BigDecimal discountAmount,
            BigDecimal taxAmount,
            BigDecimal totalInvoiceAmount,
            BigDecimal amountPaid,
            PaymentMode paymentMode,
            String referenceNo,
            Instant paidAt) {
    }

    public record ChequeResponse(
            UUID id,
            UUID paymentId,
            UUID invoiceId,
            String invoiceNumber,
            UUID studentId,
            String studentName,
            UUID centerId,
            String chequeNumber,
            String bankName,
            String branchName,
            LocalDate chequeDate,
            BigDecimal amount,
            ChequeStatus status,
            Instant clearedAt,
            String bounceReason) {
    }

    public record FeeSummaryReport(
            BigDecimal totalInvoiced,
            BigDecimal totalCollected,
            BigDecimal totalWaived,
            BigDecimal totalWrittenOff,
            BigDecimal totalOutstanding,
            BigDecimal totalTaxCollected,
            BigDecimal revenueShareAmount,
            long pendingChequesCount,
            BigDecimal pendingChequesAmount) {
    }
}
