package com.quranhifd.backend.quran.application.port.out;

import com.quranhifd.backend.quran.application.port.out.model.SurahSeedData;

import java.util.List;

public interface QuranSeedSource {
    List<SurahSeedData> fetchQuran();
}
