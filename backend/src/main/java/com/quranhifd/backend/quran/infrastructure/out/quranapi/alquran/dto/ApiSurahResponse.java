package com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.dto;

import java.util.List;

public record ApiSurahResponse(
        int number,
        String name,
        String englishName,
        String englishNameTranslation,
        String revelationType,
        List<ApiAyahResponse> ayahs
) {
}
