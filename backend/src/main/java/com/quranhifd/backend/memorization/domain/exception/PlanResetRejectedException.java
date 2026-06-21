package com.quranhifd.backend.memorization.domain.exception;

import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.PlanStatus;

public class PlanResetRejectedException extends RuntimeException {
    private final PlanId planId;
    private final PlanStatus status;

    public PlanResetRejectedException(PlanId planId, PlanStatus status) {
        super("Cannot reset plan " + planId.id() + ": status is " + status
                + " (only IN_PROGRESS plans can be reset)");
        this.planId = planId;
        this.status = status;
    }

    public PlanId getPlanId() { return planId; }
    public PlanStatus getStatus() { return status; }
}
