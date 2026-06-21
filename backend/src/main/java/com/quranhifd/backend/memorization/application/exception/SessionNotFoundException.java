package com.quranhifd.backend.memorization.application.exception;

import com.quranhifd.backend.memorization.domain.values.SessionId;

public class SessionNotFoundException extends RuntimeException {
    private final SessionId sessionId;

    public SessionNotFoundException(SessionId sessionId) {
        super("Session not found: " + sessionId.id());
        this.sessionId = sessionId;
    }

    public SessionId getSessionId() {
        return sessionId;
    }
}
