package com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.dto;

public record AlQuranApiResponse(
        int code,
        String status,
        AlQuranDataResponse data
) {
}
