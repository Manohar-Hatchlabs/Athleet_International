package com.athleet.academy.expense.dto;

import com.athleet.academy.expense.domain.ExpenseStatus;
import com.athleet.core.common.paging.PageResponse;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class ExpenseDtos {

    private ExpenseDtos() {}

    public record ExpenseRequest(
            @NotNull LocalDate expenseDate,
            @NotBlank @Size(max = 200) String title,
            @NotBlank @Size(max = 80) String category,
            @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal amount,
            UUID centerId,
            UUID staffUserId,
            @Size(max = 2000) String description,
            UUID receiptFileId
    ) {}

    public record ExpenseResponse(
            UUID id,
            UUID organizationId,
            UUID centerId,
            String centerName,
            UUID staffUserId,
            String staffName,
            LocalDate expenseDate,
            String title,
            String category,
            BigDecimal amount,
            String description,
            UUID receiptFileId,
            String receiptUrl,
            ExpenseStatus status,
            UUID reviewedByUserId,
            String reviewedByName,
            Instant reviewedAt,
            String rejectionReason,
            Instant createdAt,
            boolean canEdit,
            boolean canApprove
    ) {}

    public record ExpenseSummaryResponse(
            long pendingCount,
            long approvedCount,
            long rejectedCount,
            BigDecimal pendingAmount,
            BigDecimal approvedAmount,
            BigDecimal rejectedAmount
    ) {}

    public record ExpenseListResponse(
            PageResponse<ExpenseResponse> page,
            ExpenseSummaryResponse summary
    ) {}

    public record StaffOption(
            UUID id,
            String name
    ) {}
}
