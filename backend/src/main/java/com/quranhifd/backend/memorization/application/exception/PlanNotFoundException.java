package com.quranhifd.backend.memorization.application.exception;

import com.quranhifd.backend.memorization.domain.values.PlanId;

public class PlanNotFoundException extends RuntimeException {
    private final PlanId planId;

    public PlanNotFoundException(PlanId planId) {
        super("Plan not found: " + planId.id());
        this.planId = planId;
    }

    public PlanId getPlanId() { return planId; }
}
