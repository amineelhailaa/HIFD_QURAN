package com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.dto;

import java.util.List;

public record AlQuranDataResponse(
        List<ApiSurahResponse> surahs
) {
}
