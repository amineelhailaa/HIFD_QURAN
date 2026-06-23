package com.quranhifd.backend.quran.infrastructure.in.web.dto;

import com.quranhifd.backend.quran.application.dto.AyahResult;

import java.util.UUID;

public record AyahResponse(
        UUID id,
        UUID surahId,
        int rankInSurah,
        String content,
        int pageNumber
) {
    public static AyahResponse from(AyahResult result) {
        return new AyahResponse(
                result.id(),
                result.surahId(),
                result.rankInSurah(),
                result.content(),
                result.pageNumber()
        );
    }
}
