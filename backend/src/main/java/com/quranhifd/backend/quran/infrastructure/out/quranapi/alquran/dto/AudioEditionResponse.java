package com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.dto;

public record AudioEditionResponse(
        String identifier,
        String language,
        String name,
        String englishName,
        String format,
        String type,
        String direction
) {
}
