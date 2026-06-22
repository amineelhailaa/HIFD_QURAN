package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.application.dto.BlockResult;
import com.quranhifd.backend.memorization.domain.values.BlockPhase;

import java.util.List;
import java.util.UUID;

public record BlockResponse(
        UUID blockId,
        List<AyahViewResponse> ayahViews,
        BlockPhase phase,
        int order,
        boolean isLastBlock
) {
    public static BlockResponse from(BlockResult result) {
        return new BlockResponse(
                result.blockId(),
                result.ayahViews().stream().map(AyahViewResponse::from).toList(),
                result.phase(),
                result.order(),
                result.isLastBlock()
        );
    }
}
