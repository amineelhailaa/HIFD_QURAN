package com.quranhifd.backend.memorization.domain.exception;

import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.PlanStatus;

public class PlanSettingsUpdateRejectedException extends RuntimeException {

    public PlanSettingsUpdateRejectedException(PlanId planId, PlanStatus status) {
        super("Plan " + planId.id() + " settings cannot be updated while status is " + status);
    }
}
