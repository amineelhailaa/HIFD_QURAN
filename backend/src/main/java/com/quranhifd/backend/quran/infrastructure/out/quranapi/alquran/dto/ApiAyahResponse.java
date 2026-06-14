package com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.dto;

public record ApiAyahResponse(
        int number,
        String text,
        int numberInSurah,
        int juz,
        int manzil,
        int page,
        int ruku,
        int hizbQuarter,
        Object sajda
) {
}
