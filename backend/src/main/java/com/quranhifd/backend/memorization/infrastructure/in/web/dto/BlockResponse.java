package com.quranhifd.backend.memorization.infrastructure.in.web.dto;

import com.quranhifd.backend.memorization.application.dto.BlockResult;
import com.quranhifd.backend.memorization.domain.values.BlockPhase;

import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

@Schema(description = "Representation of a learning block containing a set of Ayahs within a study session")
public record BlockResponse(
        @Schema(description = "Unique identifier of the block", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID blockId,

        @Schema(description = "Ordered list of Ayahs to study/practice in this block")
        List<AyahViewResponse> ayahViews,

        @Schema(description = "Current learning phase of the block", example = "LEARN")
        BlockPhase phase,

        @Schema(description = "Index/order of the block in the current session", example = "1")
        int order,

        @Schema(description = "Indicates if this is the final block in the current study session", example = "false")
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
