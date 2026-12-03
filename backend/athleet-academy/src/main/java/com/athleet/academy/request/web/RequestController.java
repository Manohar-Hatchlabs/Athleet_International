package com.athleet.academy.request.web;

import com.athleet.academy.expense.domain.ExpenseStatus;
import com.athleet.academy.expense.dto.ExpenseDtos.ExpenseListResponse;
import com.athleet.academy.expense.dto.ExpenseDtos.ExpenseResponse;
import com.athleet.academy.expense.dto.ExpenseDtos.StaffOption;
import com.athleet.academy.request.domain.DeleteTargetType;
import com.athleet.academy.request.domain.RequestStatus;
import com.athleet.academy.request.dto.RequestDtos.CreateDeleteRequest;
import com.athleet.academy.request.dto.RequestDtos.CreateItemRequest;
import com.athleet.academy.request.dto.RequestDtos.DeleteRequestResponse;
import com.athleet.academy.request.dto.RequestDtos.ItemRequestResponse;
import com.athleet.academy.request.dto.RequestDtos.ReviewRequest;
import com.athleet.academy.request.dto.RequestDtos.TargetOption;
import com.athleet.academy.request.service.RequestService;
import com.athleet.core.common.paging.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orgs/{orgId}/requests")
@Tag(name = "Requests", description = "Expense approvals and delete requests")
public class RequestController {

    private final RequestService service;

    public RequestController(RequestService service) {
        this.service = service;
    }

    @GetMapping("/expenses")
    @Operation(summary = "List expense requests for review")
    public ExpenseListResponse listExpenseRequests(
            @PathVariable UUID orgId,
            @RequestParam(required = false) UUID staffUserId,
            @RequestParam(required = false) ExpenseStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return service.listExpenseRequests(orgId, staffUserId, status, fromDate, toDate, search, page, size);
    }

    @GetMapping("/expenses/staff-options")
    @Operation(summary = "List active staff options for expense request filtering")
    public List<StaffOption> expenseStaffOptions(@PathVariable UUID orgId) {
        return service.expenseStaffOptions(orgId);
    }

    @PostMapping("/expenses/{expenseId}/review")
    @Operation(summary = "Approve or reject an expense request")
    public ExpenseResponse reviewExpense(
            @PathVariable UUID orgId,
            @PathVariable UUID expenseId,
            @Valid @RequestBody ReviewRequest request) {
        return service.reviewExpenseRequest(orgId, expenseId, request);
    }

    @GetMapping("/deletes")
    @Operation(summary = "List delete requests")
    public PageResponse<DeleteRequestResponse> listDeleteRequests(
            @PathVariable UUID orgId,
            @RequestParam(required = false) DeleteTargetType targetType,
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return service.listDeleteRequests(orgId, targetType, status, search, page, size);
    }

    @PostMapping("/deletes")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a delete request")
    public DeleteRequestResponse createDeleteRequest(
            @PathVariable UUID orgId,
            @Valid @RequestBody CreateDeleteRequest request) {
        return service.createDeleteRequest(orgId, request);
    }

    @PostMapping("/deletes/{requestId}/review")
    @Operation(summary = "Approve or reject a delete request")
    public DeleteRequestResponse reviewDeleteRequest(
            @PathVariable UUID orgId,
            @PathVariable UUID requestId,
            @Valid @RequestBody ReviewRequest request) {
        return service.reviewDeleteRequest(orgId, requestId, request);
    }

    @GetMapping("/delete-targets")
    @Operation(summary = "Search records eligible for a delete request")
    public List<TargetOption> targetOptions(
            @PathVariable UUID orgId,
            @RequestParam DeleteTargetType targetType,
            @RequestParam(required = false) String search) {
        return service.targetOptions(orgId, targetType, search);
    }

    @GetMapping("/item-types")
    @Operation(summary = "List what an item request can be raised for")
    public List<String> itemTypes(@PathVariable UUID orgId) {
        return service.itemTypes(orgId);
    }

    @GetMapping("/items")
    @Operation(summary = "List raised item requests")
    public PageResponse<ItemRequestResponse> listItemRequests(
            @PathVariable UUID orgId,
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return service.listItemRequests(orgId, status, search, page, size);
    }

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Raise a new item request")
    public ItemRequestResponse createItemRequest(
            @PathVariable UUID orgId,
            @Valid @RequestBody CreateItemRequest request) {
        return service.createItemRequest(orgId, request);
    }

    @PostMapping("/items/{requestId}/review")
    @Operation(summary = "Approve or reject a raised item request")
    public ItemRequestResponse reviewItemRequest(
            @PathVariable UUID orgId,
            @PathVariable UUID requestId,
            @Valid @RequestBody ReviewRequest request) {
        return service.reviewItemRequest(orgId, requestId, request);
    }
}
