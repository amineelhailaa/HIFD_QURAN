package com.quranhifd.backend.quran.application.port.out.model;

import java.util.List;

public record SurahSeedData(
        int rank,
        String name,
        List<AyahSeedData> ayahs
) {
}
