package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.application.dto.SessionResult;
import com.quranhifd.backend.memorization.domain.values.SessionStatus;

import java.util.List;
import java.util.UUID;

public record SessionResponse(
        UUID sessionId,
        UUID planId,
        SessionStatus status,
        List<BlockResponse> blocks
) {
    public static SessionResponse from(SessionResult result) {
        return new SessionResponse(
                result.sessionId(),
                result.planId(),
                result.status(),
                result.blocks().stream().map(BlockResponse::from).toList()
        );
    }
}
