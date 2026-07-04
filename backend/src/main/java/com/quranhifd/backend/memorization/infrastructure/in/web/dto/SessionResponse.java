package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.application.dto.SessionResult;
import com.quranhifd.backend.memorization.domain.values.SessionStatus;

import java.time.LocalDateTime;
import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

@Schema(description = "Representation of a study session containing blocks of Ayahs to learn/practice")
public record SessionResponse(
        @Schema(description = "Unique identifier of the study session", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID sessionId,

        @Schema(description = "UUID of the memorization plan this session belongs to", example = "987f6543-e89b-12d3-a456-426614174000")
        UUID planId,

        @Schema(description = "Lifecycle status of the session", example = "ACTIVE")
        SessionStatus status,

        @Schema(description = "Timestamp when the session was completed (null while active)", nullable = true)
        LocalDateTime completedAt,

        @Schema(description = "List of learning blocks to study/complete in this session")
        List<BlockResponse> blocks
) {
    public static SessionResponse from(SessionResult result) {
        return new SessionResponse(
                result.sessionId(),
                result.planId(),
                result.status(),
                result.completedAt(),
                result.blocks().stream().map(BlockResponse::from).toList()
        );
    }
}
