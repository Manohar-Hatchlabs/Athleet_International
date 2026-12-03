package com.athleet.academy.expense.web;

import com.athleet.academy.expense.domain.ExpenseStatus;
import com.athleet.academy.expense.dto.ExpenseDtos.ExpenseListResponse;
import com.athleet.academy.expense.dto.ExpenseDtos.ExpenseRequest;
import com.athleet.academy.expense.dto.ExpenseDtos.ExpenseResponse;
import com.athleet.academy.expense.dto.ExpenseDtos.StaffOption;
import com.athleet.academy.expense.service.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orgs/{orgId}/expenses")
@Tag(name = "Expenses", description = "Staff expense claims and summary")
public class ExpenseController {

    private final ExpenseService service;

    public ExpenseController(ExpenseService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List expenses with summary totals")
    public ExpenseListResponse list(
            @PathVariable UUID orgId,
            @RequestParam(required = false) UUID staffUserId,
            @RequestParam(required = false) ExpenseStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return service.list(orgId, staffUserId, status, fromDate, toDate, search, page, size);
    }

    @GetMapping("/{expenseId}")
    @Operation(summary = "Get expense detail")
    public ExpenseResponse get(@PathVariable UUID orgId, @PathVariable UUID expenseId) {
        return service.get(orgId, expenseId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create an expense claim")
    public ExpenseResponse create(@PathVariable UUID orgId, @Valid @RequestBody ExpenseRequest request) {
        return service.create(orgId, request);
    }

    @PutMapping("/{expenseId}")
    @Operation(summary = "Update a pending expense claim")
    public ExpenseResponse update(
            @PathVariable UUID orgId,
            @PathVariable UUID expenseId,
            @Valid @RequestBody ExpenseRequest request) {
        return service.update(orgId, expenseId, request);
    }

    @DeleteMapping("/{expenseId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a pending expense claim")
    public void delete(@PathVariable UUID orgId, @PathVariable UUID expenseId) {
        service.delete(orgId, expenseId);
    }

    @GetMapping("/categories")
    @Operation(summary = "List the categories offered for an expense claim")
    public List<String> categories(@PathVariable UUID orgId) {
        return service.categories(orgId);
    }

    @GetMapping("/staff-options")
    @Operation(summary = "List active staff options for expense filtering and claims")
    public List<StaffOption> staffOptions(@PathVariable UUID orgId) {
        return service.staffOptions(orgId);
    }

    @GetMapping("/export")
    @Operation(summary = "Export filtered expenses as CSV")
    public ResponseEntity<byte[]> export(
            @PathVariable UUID orgId,
            @RequestParam(required = false) UUID staffUserId,
            @RequestParam(required = false) ExpenseStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) String search) {
        byte[] csv = service.exportCsv(orgId, staffUserId, status, fromDate, toDate, search);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv; charset=utf-8"));
        headers.setContentDisposition(ContentDisposition.attachment().filename("expenses.csv").build());
        return ResponseEntity.ok().headers(headers).body(csv);
    }
}
