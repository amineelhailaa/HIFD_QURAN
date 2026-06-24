package com.quranhifd.backend.quran.infrastructure.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import java.util.List;

@Schema(description = "Generic wrapper representing a paginated data response")
public record PagedResponse<T>(
        @Schema(description = "List of elements on the current page")
        List<T> content,

        @Schema(description = "Zero-based index of the current page", example = "0")
        int page,

        @Schema(description = "Number of elements requested per page", example = "10")
        int size,

        @Schema(description = "Total number of elements across all pages", example = "114")
        long totalElements,

        @Schema(description = "Total number of pages based on totalElements and size", example = "12")
        int totalPages
) {
    public static <T> PagedResponse<T> from(Page<T> source) {
        return new PagedResponse<>(
                source.getContent(),
                source.getNumber(),
                source.getSize(),
                source.getTotalElements(),
                source.getTotalPages()
        );
    }
}
