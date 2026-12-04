package com.athleet.fees.service;

import com.athleet.core.audit.service.AuditService;
import com.athleet.core.common.error.BusinessRuleException;
import com.athleet.core.common.error.ConflictException;
import com.athleet.core.common.error.NotFoundException;
import com.athleet.core.iam.domain.AccessLevel;
import com.athleet.core.iam.domain.AppModule;
import com.athleet.core.iam.service.AccessService;
import com.athleet.core.iam.service.OrgAccess;
import com.athleet.core.organization.domain.Organization;
import com.athleet.core.organization.repository.OrganizationRepository;
import com.athleet.fees.domain.BillingCycle;
import com.athleet.fees.domain.FeePlan;
import com.athleet.fees.dto.FeeDtos.FeePlanRequest;
import com.athleet.fees.dto.FeeDtos.FeePlanResponse;
import com.athleet.fees.repository.FeePlanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class FeePlanService {

    private final AccessService access;
    private final FeePlanRepository plans;
    private final OrganizationRepository organizations;
    private final AuditService audit;

    public FeePlanService(AccessService access, FeePlanRepository plans,
                          OrganizationRepository organizations, AuditService audit) {
        this.access = access;
        this.plans = plans;
        this.organizations = organizations;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<FeePlanResponse> list(UUID orgId, boolean activeOnly) {
        access.require(orgId, AppModule.FEES, AccessLevel.VIEW);
        List<FeePlan> list = activeOnly
                ? plans.findByOrganizationIdAndActiveTrueOrderByNameAsc(orgId)
                : plans.findByOrganizationIdOrderByNameAsc(orgId);
        return list.stream().map(FeePlanService::toDto).toList();
    }

    @Transactional
    public FeePlanResponse create(UUID orgId, FeePlanRequest req) {
        OrgAccess a = access.require(orgId, AppModule.FEES, AccessLevel.MANAGE);
        validatePlan(req);
        String name = req.name().trim();
        if (plans.existsByOrganizationIdAndNameIgnoreCase(orgId, name)) {
            throw new ConflictException("A fee plan with this name already exists.");
        }
        String currency = organizations.findById(orgId).map(Organization::getCurrency).orElse("INR");
        FeePlan saved = plans.save(new FeePlan(
                orgId, name, clean(req.description()), req.billingCycle(),
                req.amount(), req.billingCycle() == BillingCycle.SESSION_PACK ? req.sessionCount() : null,
                currency, req.taxApplicable()));
        saved.setActive(req.active());
        audit.record(orgId, a.userId(), "FEE_PLAN", saved.getId(), "CREATE", "Created fee plan cycle=" + saved.getBillingCycle());
        return toDto(saved);
    }

    @Transactional
    public FeePlanResponse update(UUID orgId, UUID planId, FeePlanRequest req) {
        OrgAccess a = access.require(orgId, AppModule.FEES, AccessLevel.MANAGE);
        validatePlan(req);
        FeePlan plan = plans.findByIdAndOrganizationId(planId, orgId)
                .orElseThrow(() -> new NotFoundException("Fee plan not found."));
        String name = req.name().trim();
        if (plans.existsByOrganizationIdAndNameIgnoreCaseAndIdNot(orgId, name, planId)) {
            throw new ConflictException("A fee plan with this name already exists.");
        }
        plan.update(name, clean(req.description()), req.billingCycle(), req.amount(),
                req.billingCycle() == BillingCycle.SESSION_PACK ? req.sessionCount() : null,
                req.taxApplicable(), req.active());
        audit.record(orgId, a.userId(), "FEE_PLAN", planId, "UPDATE", "Updated fee plan");
        return toDto(plan);
    }

    private static void validatePlan(FeePlanRequest req) {
        if (req.billingCycle() == BillingCycle.SESSION_PACK && (req.sessionCount() == null || req.sessionCount() <= 0)) {
            throw new BusinessRuleException("SESSION_COUNT_REQUIRED", "Session count is required for session-based plans.");
        }
    }

    private static String clean(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private static FeePlanResponse toDto(FeePlan p) {
        return new FeePlanResponse(p.getId(), p.getName(), p.getDescription(), p.getBillingCycle(),
                p.getAmount(), p.getSessionCount(), p.getCurrency(), p.isTaxApplicable(), p.isActive());
    }
}
