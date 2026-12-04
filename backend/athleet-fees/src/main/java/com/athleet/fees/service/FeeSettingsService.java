package com.athleet.fees.service;

import com.athleet.core.audit.service.AuditService;
import com.athleet.core.iam.domain.AccessLevel;
import com.athleet.core.iam.domain.AppModule;
import com.athleet.core.iam.service.AccessService;
import com.athleet.core.iam.service.OrgAccess;
import com.athleet.fees.domain.FeeSettings;
import com.athleet.fees.dto.FeeDtos.FeeSettingsRequest;
import com.athleet.fees.dto.FeeDtos.FeeSettingsResponse;
import com.athleet.fees.gateway.PaymentGateway;
import com.athleet.fees.repository.FeeSettingsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

@Service
public class FeeSettingsService {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    private static final BigDecimal HUNDRED = new BigDecimal("100.00");

    private final AccessService access;
    private final FeeSettingsRepository repository;
    private final PaymentGateway gateway;
    private final AuditService audit;

    public FeeSettingsService(AccessService access, FeeSettingsRepository repository,
                              PaymentGateway gateway, AuditService audit) {
        this.access = access;
        this.repository = repository;
        this.gateway = gateway;
        this.audit = audit;
    }

    @Transactional
    public FeeSettingsResponse get(UUID orgId) {
        access.require(orgId, AppModule.SETTINGS, AccessLevel.VIEW);
        return toDto(loadOrCreate(orgId));
    }

    @Transactional
    public FeeSettingsResponse update(UUID orgId, FeeSettingsRequest req) {
        OrgAccess a = access.require(orgId, AppModule.SETTINGS, AccessLevel.MANAGE);
        FeeSettings s = loadOrCreate(orgId);
        s.update(req.onlinePaymentsEnabled(), req.partialPaymentsAllowed(), req.taxEnabled(),
                req.taxName().trim(), req.taxPercent(), req.taxInclusive(),
                req.gstin() == null || req.gstin().isBlank() ? null : req.gstin().trim().toUpperCase(),
                req.invoicePrefix().trim().toUpperCase(), req.receiptPrefix().trim().toUpperCase(),
                req.revenueSharePercent());
        audit.record(orgId, a.userId(), "FEE_SETTINGS", orgId, "UPDATE",
                "Updated fee settings online=" + req.onlinePaymentsEnabled() + " tax=" + req.taxEnabled());
        return toDto(s);
    }

    @Transactional
    public FeeSettings loadOrCreate(UUID orgId) {
        return repository.findByOrganizationId(orgId)
                .orElseGet(() -> repository.save(new FeeSettings(orgId)));
    }

    public String currentFinancialYear() {
        LocalDate today = LocalDate.now(IST);
        int year = today.getMonthValue() >= 4 ? today.getYear() : today.getYear() - 1;
        return year + "-" + String.format("%02d", (year + 1) % 100);
    }

    public String nextInvoiceNumber(FeeSettings settings, String fy) {
        long seq = repository.nextNumber();
        return settings.getInvoicePrefix() + "-" + fy + "-" + String.format("%05d", seq);
    }

    public String nextReceiptNumber(FeeSettings settings, String fy) {
        long seq = repository.nextNumber();
        return settings.getReceiptPrefix() + "-" + fy + "-" + String.format("%05d", seq);
    }

    public TaxBreakdown computeTax(FeeSettings settings, BigDecimal netAmount, boolean taxApplicable) {
        BigDecimal net = netAmount.setScale(2, RoundingMode.HALF_UP);
        if (!taxApplicable || !settings.isTaxEnabled() || settings.getTaxPercent().compareTo(BigDecimal.ZERO) <= 0) {
            return new TaxBreakdown(net, BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), net);
        }
        BigDecimal rate = settings.getTaxPercent();
        if (settings.isTaxInclusive()) {
            BigDecimal divisor = BigDecimal.ONE.add(rate.divide(HUNDRED, 6, RoundingMode.HALF_UP));
            BigDecimal base = net.divide(divisor, 2, RoundingMode.HALF_UP);
            BigDecimal tax = net.subtract(base);
            return new TaxBreakdown(base, tax, net);
        }
        BigDecimal tax = net.multiply(rate).divide(HUNDRED, 2, RoundingMode.HALF_UP);
        return new TaxBreakdown(net, tax, net.add(tax));
    }

    private FeeSettingsResponse toDto(FeeSettings s) {
        return new FeeSettingsResponse(
                s.isOnlinePaymentsEnabled(), s.isPartialPaymentsAllowed(), s.isTaxEnabled(),
                s.getTaxName(), s.getTaxPercent(), s.isTaxInclusive(), s.getGstin(),
                s.getInvoicePrefix(), s.getReceiptPrefix(), s.getRevenueSharePercent(), gateway.providerName());
    }

    public record TaxBreakdown(BigDecimal base, BigDecimal tax, BigDecimal total) {}
}
