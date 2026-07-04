package com.quranhifd.backend.quran.application.dto;

import java.util.UUID;

public record AyahResult(
        UUID id,
        UUID surahId,
        int rankInSurah,
        String content,
        int pageNumber
) {
}
