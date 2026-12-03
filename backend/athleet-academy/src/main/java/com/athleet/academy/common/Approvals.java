package com.athleet.academy.common;

import com.athleet.core.common.error.BusinessRuleException;
import com.athleet.core.iam.service.AccessService;
import com.athleet.core.iam.service.OrgAccess;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Nobody approves their own claim or request, except the academy Owner who has no one above them. */
@Component
public class Approvals {

    private final AccessService access;

    public Approvals(AccessService access) {
        this.access = access;
    }

    /** Resolve once per list, then pass to {@link #mayApprove}. */
    public boolean canSelfApprove(OrgAccess a) {
        return access.isOwner(a.organizationId());
    }

    public static boolean mayApprove(OrgAccess a, UUID requesterUserId, boolean canSelfApprove) {
        return canSelfApprove || !a.userId().equals(requesterUserId);
    }

    public void requireNotOwnRequest(OrgAccess a, UUID requesterUserId) {
        if (!mayApprove(a, requesterUserId, canSelfApprove(a))) {
            throw new BusinessRuleException("SELF_APPROVAL", "You cannot approve your own request. Ask someone else to review it.");
        }
    }
}
