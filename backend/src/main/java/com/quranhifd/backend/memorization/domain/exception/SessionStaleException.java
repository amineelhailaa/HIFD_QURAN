package com.quranhifd.backend.memorization.domain.exception;

import com.quranhifd.backend.memorization.domain.values.SessionId;
import com.quranhifd.backend.memorization.domain.values.PlanId;

public class SessionStaleException extends RuntimeException {
    private final SessionId sessionId;
    private final PlanId planId;
    private final long sessionVersion;
    private final long planVersion;

    public SessionStaleException(SessionId sessionId, PlanId planId, long sessionVersion, long planVersion) {
        super("Session " + sessionId.id() + " is stale: version " + sessionVersion
                + " != plan version " + planVersion + " for plan " + planId.id());
        this.sessionId = sessionId;
        this.planId = planId;
        this.sessionVersion = sessionVersion;
        this.planVersion = planVersion;
    }

    public SessionId getSessionId() { return sessionId; }
    public PlanId getPlanId() { return planId; }
    public long getSessionVersion() { return sessionVersion; }
    public long getPlanVersion() { return planVersion; }
}
