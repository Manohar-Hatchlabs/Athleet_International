package com.athleet.fees.web;

import com.athleet.core.common.paging.PageResponse;
import com.athleet.fees.domain.AssignmentStatus;
import com.athleet.fees.domain.ChequeStatus;
import com.athleet.fees.domain.InvoiceStatus;
import com.athleet.fees.domain.OrderType;
import com.athleet.fees.domain.PaymentMode;
import com.athleet.fees.domain.PaymentStatus;
import com.athleet.fees.dto.FeeDtos.AssignFeePlanRequest;
import com.athleet.fees.dto.FeeDtos.ChequeResponse;
import com.athleet.fees.dto.FeeDtos.CreateInvoiceRequest;
import com.athleet.fees.dto.FeeDtos.ExemptionRequest;
import com.athleet.fees.dto.FeeDtos.ExtendDueDateRequest;
import com.athleet.fees.dto.FeeDtos.FeePlanRequest;
import com.athleet.fees.dto.FeeDtos.FeePlanResponse;
import com.athleet.fees.dto.FeeDtos.FeeSettingsRequest;
import com.athleet.fees.dto.FeeDtos.FeeSettingsResponse;
import com.athleet.fees.dto.FeeDtos.FeeSummaryReport;
import com.athleet.fees.dto.FeeDtos.InvoiceResponse;
import com.athleet.fees.dto.FeeDtos.ManualPaymentRequest;
import com.athleet.fees.dto.FeeDtos.OnlineOrderRequest;
import com.athleet.fees.dto.FeeDtos.OnlineOrderResponse;
import com.athleet.fees.dto.FeeDtos.PaymentResponse;
import com.athleet.fees.dto.FeeDtos.ReasonRequest;
import com.athleet.fees.dto.FeeDtos.ReceiptResponse;
import com.athleet.fees.dto.FeeDtos.StudentFeeAssignmentResponse;
import com.athleet.fees.dto.FeeDtos.VerifyOnlinePaymentRequest;
import com.athleet.fees.service.FeeBillingService;
import com.athleet.fees.service.FeePaymentService;
import com.athleet.fees.service.FeePlanService;
import com.athleet.fees.service.FeeReportService;
import com.athleet.fees.service.FeeSettingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@Validated
@RequestMapping("/api/v1/orgs/{orgId}")
@Tag(name = "Fees")
public class FeeController {

    private final FeeSettingsService settings;
    private final FeePlanService plans;
    private final FeeBillingService billing;
    private final FeePaymentService payments;
    private final FeeReportService reports;

    public FeeController(FeeSettingsService settings, FeePlanService plans, FeeBillingService billing,
                         FeePaymentService payments, FeeReportService reports) {
        this.settings = settings;
        this.plans = plans;
        this.billing = billing;
        this.payments = payments;
        this.reports = reports;
    }

    // ---- Fee & Tax Settings ----

    @Operation(summary = "Get fee, tax, and online payment settings")
    @GetMapping("/settings/fees")
    public FeeSettingsResponse getSettings(@PathVariable UUID orgId) {
        return settings.get(orgId);
    }

    @Operation(summary = "Update fee, tax, and online payment settings")
    @PutMapping("/settings/fees")
    public FeeSettingsResponse updateSettings(@PathVariable UUID orgId, @Valid @RequestBody FeeSettingsRequest req) {
        return settings.update(orgId, req);
    }

    // ---- Fee Plans ----

    @Operation(summary = "List fee plans")
    @GetMapping("/fees/plans")
    public List<FeePlanResponse> listPlans(@PathVariable UUID orgId,
                                           @RequestParam(defaultValue = "false") boolean activeOnly) {
        return plans.list(orgId, activeOnly);
    }

    @Operation(summary = "Create a fee plan")
    @PostMapping("/fees/plans")
    @ResponseStatus(HttpStatus.CREATED)
    public FeePlanResponse createPlan(@PathVariable UUID orgId, @Valid @RequestBody FeePlanRequest req) {
        return plans.create(orgId, req);
    }

    @Operation(summary = "Update a fee plan")
    @PutMapping("/fees/plans/{planId}")
    public FeePlanResponse updatePlan(@PathVariable UUID orgId, @PathVariable UUID planId,
                                      @Valid @RequestBody FeePlanRequest req) {
        return plans.update(orgId, planId, req);
    }

    // ---- Assignments & Session Packs ----

    @Operation(summary = "List student fee assignments")
    @GetMapping("/fees/assignments")
    public List<StudentFeeAssignmentResponse> listAssignments(@PathVariable UUID orgId,
                                                            @RequestParam(required = false) UUID studentId,
                                                            @RequestParam(required = false) AssignmentStatus status) {
        return billing.listAssignments(orgId, studentId, status);
    }

    @Operation(summary = "Assign a fee plan to a student (supports EMI and session packs)")
    @PostMapping("/fees/assignments")
    @ResponseStatus(HttpStatus.CREATED)
    public List<InvoiceResponse> assignPlan(@PathVariable UUID orgId, @Valid @RequestBody AssignFeePlanRequest req) {
        return billing.assignPlan(orgId, req);
    }

    @Operation(summary = "Consume sessions from a session-based fee assignment")
    @PostMapping("/fees/assignments/{assignmentId}/consume-sessions")
    public StudentFeeAssignmentResponse consumeSession(@PathVariable UUID orgId, @PathVariable UUID assignmentId,
                                                       @RequestParam(defaultValue = "1") @Min(1) @Max(50) int count) {
        return billing.consumeSession(orgId, assignmentId, count);
    }

    // ---- Invoices & Sales Orders ----

    @Operation(summary = "List invoices and sales orders")
    @GetMapping("/fees/invoices")
    public PageResponse<InvoiceResponse> listInvoices(@PathVariable UUID orgId,
                                                      @RequestParam(required = false) UUID studentId,
                                                      @RequestParam(required = false) InvoiceStatus status,
                                                      @RequestParam(required = false) OrderType orderType,
                                                      @RequestParam(required = false) LocalDate fromDate,
                                                      @RequestParam(required = false) LocalDate toDate,
                                                      @RequestParam(required = false) @Size(max = 100) String search,
                                                      @RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "20") int size) {
        return billing.listInvoices(orgId, studentId, status, orderType, fromDate, toDate, search, page, size);
    }

    @Operation(summary = "Create an ad-hoc invoice or sales order")
    @PostMapping("/fees/invoices")
    @ResponseStatus(HttpStatus.CREATED)
    public InvoiceResponse createInvoice(@PathVariable UUID orgId, @Valid @RequestBody CreateInvoiceRequest req) {
        return billing.createInvoice(orgId, req);
    }

    @Operation(summary = "Extend invoice due date")
    @PostMapping("/fees/invoices/{invoiceId}/extend-due-date")
    public InvoiceResponse extendDueDate(@PathVariable UUID orgId, @PathVariable UUID invoiceId,
                                         @Valid @RequestBody ExtendDueDateRequest req) {
        return billing.extendDueDate(orgId, invoiceId, req);
    }

    @Operation(summary = "Apply fee exemption/waiver")
    @PostMapping("/fees/invoices/{invoiceId}/exempt")
    public InvoiceResponse exempt(@PathVariable UUID orgId, @PathVariable UUID invoiceId,
                                  @Valid @RequestBody ExemptionRequest req) {
        return billing.applyExemption(orgId, invoiceId, req);
    }

    @Operation(summary = "Write off remaining invoice balance")
    @PostMapping("/fees/invoices/{invoiceId}/write-off")
    public InvoiceResponse writeOff(@PathVariable UUID orgId, @PathVariable UUID invoiceId,
                                    @Valid @RequestBody ReasonRequest req) {
        return billing.writeOff(orgId, invoiceId, req.reason());
    }

    @Operation(summary = "Revert a write-off on an invoice")
    @PostMapping("/fees/invoices/{invoiceId}/revert-write-off")
    public InvoiceResponse revertWriteOff(@PathVariable UUID orgId, @PathVariable UUID invoiceId) {
        return billing.revertWriteOff(orgId, invoiceId);
    }

    @Operation(summary = "Cancel an unpaid invoice")
    @PostMapping("/fees/invoices/{invoiceId}/cancel")
    public InvoiceResponse cancel(@PathVariable UUID orgId, @PathVariable UUID invoiceId) {
        return billing.cancelInvoice(orgId, invoiceId);
    }

    // ---- Payments & Receipts ----

    @Operation(summary = "List payments (Payment Tracker)")
    @GetMapping("/fees/payments")
    public PageResponse<PaymentResponse> listPayments(@PathVariable UUID orgId,
                                                      @RequestParam(required = false) UUID studentId,
                                                      @RequestParam(required = false) PaymentStatus status,
                                                      @RequestParam(required = false) PaymentMode mode,
                                                      @RequestParam(required = false) Instant fromTs,
                                                      @RequestParam(required = false) Instant toTs,
                                                      @RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "20") int size) {
        return payments.listPayments(orgId, studentId, status, mode, fromTs, toTs, page, size);
    }

    @Operation(summary = "Record a manual or cheque payment")
    @PostMapping("/fees/payments/manual")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse recordManual(@PathVariable UUID orgId, @Valid @RequestBody ManualPaymentRequest req) {
        return payments.recordManualPayment(orgId, req);
    }

    @Operation(summary = "Create an online payment order / payment link (Razorpay or placeholder)")
    @PostMapping("/fees/payments/online-order")
    @ResponseStatus(HttpStatus.CREATED)
    public OnlineOrderResponse createOnlineOrder(@PathVariable UUID orgId, @Valid @RequestBody OnlineOrderRequest req) {
        return payments.createOnlineOrder(orgId, req);
    }

    @Operation(summary = "Verify and capture an online payment")
    @PostMapping("/fees/payments/verify-online")
    public PaymentResponse verifyOnline(@PathVariable UUID orgId, @Valid @RequestBody VerifyOnlinePaymentRequest req) {
        return payments.verifyOnlinePayment(orgId, req);
    }

    @Operation(summary = "Get printable payment receipt")
    @GetMapping("/fees/payments/{paymentId}/receipt")
    public ReceiptResponse receipt(@PathVariable UUID orgId, @PathVariable UUID paymentId) {
        return payments.receipt(orgId, paymentId);
    }

    // ---- Cheque Tracker ----

    @Operation(summary = "List cheques (Cheque Tracker)")
    @GetMapping("/fees/cheques")
    public PageResponse<ChequeResponse> listCheques(@PathVariable UUID orgId,
                                                    @RequestParam(required = false) ChequeStatus status,
                                                    @RequestParam(required = false) @Size(max = 100) String search,
                                                    @RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "20") int size) {
        return payments.listCheques(orgId, status, search, page, size);
    }

    @Operation(summary = "Mark cheque as deposited")
    @PostMapping("/fees/cheques/{chequeId}/deposit")
    public ChequeResponse depositCheque(@PathVariable UUID orgId, @PathVariable UUID chequeId) {
        return payments.depositCheque(orgId, chequeId);
    }

    @Operation(summary = "Mark cheque as cleared and credit linked invoice")
    @PostMapping("/fees/cheques/{chequeId}/clear")
    public ChequeResponse clearCheque(@PathVariable UUID orgId, @PathVariable UUID chequeId) {
        return payments.clearCheque(orgId, chequeId);
    }

    @Operation(summary = "Mark cheque as bounced")
    @PostMapping("/fees/cheques/{chequeId}/bounce")
    public ChequeResponse bounceCheque(@PathVariable UUID orgId, @PathVariable UUID chequeId,
                                       @Valid @RequestBody ReasonRequest req) {
        return payments.bounceCheque(orgId, chequeId, req.reason());
    }

    @Operation(summary = "Cancel a pending cheque")
    @PostMapping("/fees/cheques/{chequeId}/cancel")
    public ChequeResponse cancelCheque(@PathVariable UUID orgId, @PathVariable UUID chequeId) {
        return payments.cancelCheque(orgId, chequeId);
    }

    // ---- Reports & CSV Export ----

    @Operation(summary = "Get fee summary report (revenue, tax, revenue share, outstanding, write-offs, cheques)")
    @GetMapping("/fees/reports/summary")
    public FeeSummaryReport summary(@PathVariable UUID orgId,
                                    @RequestParam(required = false) LocalDate fromDate,
                                    @RequestParam(required = false) LocalDate toDate) {
        return reports.summary(orgId, fromDate, toDate);
    }

    @Operation(summary = "Export invoices and fee report as formula-guarded CSV")
    @GetMapping("/fees/reports/export.csv")
    public ResponseEntity<byte[]> exportCsv(@PathVariable UUID orgId,
                                            @RequestParam(required = false) LocalDate fromDate,
                                            @RequestParam(required = false) LocalDate toDate) {
        byte[] csv = reports.exportInvoicesCsv(orgId, fromDate, toDate).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename("fee-report.csv").build().toString())
                .body(csv);
    }
}
