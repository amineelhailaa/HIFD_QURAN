package com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.dto;

import java.util.List;

public record AudioEditionApiResponse(
        int code,
        String status,
        List<AudioEditionResponse> data
) {
}
