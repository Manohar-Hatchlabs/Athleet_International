package com.athleet.fees.domain;

import com.athleet.core.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Entity
@Table(name = "fee_plan")
public class FeePlan extends BaseEntity {

    @Column(name = "organization_id", nullable = false, updatable = false)
    private UUID organizationId;

    @Column(nullable = false)
    private String name;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "billing_cycle", nullable = false)
    private BillingCycle billingCycle;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "session_count")
    private Integer sessionCount;

    @Column(nullable = false)
    private String currency;

    @Column(name = "tax_applicable", nullable = false)
    private boolean taxApplicable = true;

    @Column(nullable = false)
    private boolean active = true;

    protected FeePlan() {
    }

    public FeePlan(UUID organizationId, String name, String description, BillingCycle billingCycle,
                   BigDecimal amount, Integer sessionCount, String currency, boolean taxApplicable) {
        this.organizationId = organizationId;
        this.name = name;
        this.description = description;
        this.billingCycle = billingCycle;
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.sessionCount = sessionCount;
        this.currency = currency;
        this.taxApplicable = taxApplicable;
    }

    public void update(String name, String description, BillingCycle billingCycle,
                       BigDecimal amount, Integer sessionCount, boolean taxApplicable, boolean active) {
        this.name = name;
        this.description = description;
        this.billingCycle = billingCycle;
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.sessionCount = sessionCount;
        this.taxApplicable = taxApplicable;
        this.active = active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public UUID getOrganizationId() { return organizationId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BillingCycle getBillingCycle() { return billingCycle; }
    public BigDecimal getAmount() { return amount; }
    public Integer getSessionCount() { return sessionCount; }
    public String getCurrency() { return currency; }
    public boolean isTaxApplicable() { return taxApplicable; }
    public boolean isActive() { return active; }
}
