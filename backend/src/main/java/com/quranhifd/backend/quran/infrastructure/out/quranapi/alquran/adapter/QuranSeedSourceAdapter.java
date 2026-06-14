package com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.adapter;

import com.quranhifd.backend.quran.application.port.out.QuranSeedSource;
import com.quranhifd.backend.quran.application.port.out.model.AyahSeedData;
import com.quranhifd.backend.quran.application.port.out.model.SurahSeedData;
import com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.client.AlquranApiClient;
import com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.dto.ApiAyahResponse;
import com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.dto.ApiSurahResponse;

import java.util.List;

public class QuranSeedSourceAdapter implements QuranSeedSource {
    private final AlquranApiClient alquranApiClient;

    public QuranSeedSourceAdapter(AlquranApiClient alquranApiClient) {
        this.alquranApiClient = alquranApiClient;
    }

    @Override
    public List<SurahSeedData> fetchQuran() {
        return alquranApiClient.fetchQuran().stream()
                .map(this::toSurahSeedData)
                .toList();
    }

    private SurahSeedData toSurahSeedData(ApiSurahResponse surah) {
        List<AyahSeedData> ayahs = surah.ayahs().stream()
                .map(this::toAyahSeedData)
                .toList();

        return new SurahSeedData(
                surah.number(),
                surah.name(),
                ayahs
        );
    }

    private AyahSeedData toAyahSeedData(ApiAyahResponse ayah) {
        return new AyahSeedData(
                removeLeadingBom(ayah.text()),
                ayah.numberInSurah(),
                ayah.page()
        );
    }

    private String removeLeadingBom(String text) {
        if (text != null && text.startsWith("\uFEFF")) {
            return text.substring(1);
        }
        return text;
    }
}
