package com.athleet.fees.domain;

import com.athleet.core.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Entity
@Table(name = "fee_settings")
public class FeeSettings extends BaseEntity {

    @Column(name = "organization_id", nullable = false, updatable = false, unique = true)
    private UUID organizationId;

    @Column(name = "online_payments_enabled", nullable = false)
    private boolean onlinePaymentsEnabled = false;

    @Column(name = "partial_payments_allowed", nullable = false)
    private boolean partialPaymentsAllowed = true;

    @Column(name = "tax_enabled", nullable = false)
    private boolean taxEnabled = false;

    @Column(name = "tax_name", nullable = false)
    private String taxName = "GST";

    @Column(name = "tax_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal taxPercent = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    @Column(name = "tax_inclusive", nullable = false)
    private boolean taxInclusive = false;

    private String gstin;

    @Column(name = "invoice_prefix", nullable = false)
    private String invoicePrefix = "INV";

    @Column(name = "receipt_prefix", nullable = false)
    private String receiptPrefix = "RCPT";

    @Column(name = "revenue_share_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal revenueSharePercent = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    protected FeeSettings() {
    }

    public FeeSettings(UUID organizationId) {
        this.organizationId = organizationId;
    }

    public void update(boolean onlinePaymentsEnabled, boolean partialPaymentsAllowed,
                       boolean taxEnabled, String taxName, BigDecimal taxPercent, boolean taxInclusive,
                       String gstin, String invoicePrefix, String receiptPrefix, BigDecimal revenueSharePercent) {
        this.onlinePaymentsEnabled = onlinePaymentsEnabled;
        this.partialPaymentsAllowed = partialPaymentsAllowed;
        this.taxEnabled = taxEnabled;
        this.taxName = taxName;
        this.taxPercent = taxPercent.setScale(2, RoundingMode.HALF_UP);
        this.taxInclusive = taxInclusive;
        this.gstin = gstin;
        this.invoicePrefix = invoicePrefix;
        this.receiptPrefix = receiptPrefix;
        this.revenueSharePercent = revenueSharePercent.setScale(2, RoundingMode.HALF_UP);
    }

    public UUID getOrganizationId() { return organizationId; }
    public boolean isOnlinePaymentsEnabled() { return onlinePaymentsEnabled; }
    public boolean isPartialPaymentsAllowed() { return partialPaymentsAllowed; }
    public boolean isTaxEnabled() { return taxEnabled; }
    public String getTaxName() { return taxName; }
    public BigDecimal getTaxPercent() { return taxPercent; }
    public boolean isTaxInclusive() { return taxInclusive; }
    public String getGstin() { return gstin; }
    public String getInvoicePrefix() { return invoicePrefix; }
    public String getReceiptPrefix() { return receiptPrefix; }
    public BigDecimal getRevenueSharePercent() { return revenueSharePercent; }
}
