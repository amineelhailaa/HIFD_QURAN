package com.quranhifd.backend.quran.application.port.out.model;

public record AyahSeedData(
        String content,
        int rankInSurah,
        int pageNumber
) {
}
