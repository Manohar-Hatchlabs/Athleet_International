package com.athleet.academy.request.dto;

import com.athleet.academy.request.domain.DeleteTargetType;
import com.athleet.academy.request.domain.RequestStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class RequestDtos {

    private RequestDtos() {}

    public record CreateDeleteRequest(
            @NotNull DeleteTargetType targetType,
            @NotNull UUID targetId,
            @NotBlank @Size(min = 3, max = 500) String reason
    ) {}

    public record ReviewRequest(
            @NotNull Boolean approved,
            @Size(max = 500) String reason
    ) {}

    public record DeleteRequestResponse(
            UUID id,
            UUID organizationId,
            UUID centerId,
            String centerName,
            DeleteTargetType targetType,
            UUID targetId,
            String targetLabel,
            String reason,
            UUID requestedByUserId,
            String requestedByName,
            RequestStatus status,
            UUID reviewedByUserId,
            String reviewedByName,
            Instant reviewedAt,
            String reviewNote,
            Instant createdAt,
            boolean canApprove
    ) {}

    public record TargetOption(
            UUID id,
            String label
    ) {}

    public record ItemLineRequest(
            @NotBlank @Size(max = 150) String item,
            @Size(max = 40) String size,
            @Min(1) int qty,
            @Size(max = 300) String desc
    ) {}

    public record CreateItemRequest(
            @NotBlank @Size(max = 100) String requestFor,
            UUID centerId,
            @NotEmpty @Size(max = 50) List<@Valid ItemLineRequest> items,
            @Size(max = 1000) String notes
    ) {}

    public record ItemLineResponse(
            UUID id,
            String item,
            String size,
            int qty,
            String desc
    ) {}

    public record ItemRequestResponse(
            UUID id,
            UUID organizationId,
            UUID centerId,
            String centerName,
            String requestFor,
            String notes,
            List<ItemLineResponse> items,
            UUID requestedByUserId,
            String requestedByName,
            RequestStatus status,
            UUID reviewedByUserId,
            String reviewedByName,
            Instant reviewedAt,
            String reviewNote,
            Instant createdAt,
            boolean canApprove
    ) {}
}
