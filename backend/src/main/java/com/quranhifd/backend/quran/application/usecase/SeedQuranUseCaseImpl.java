package com.quranhifd.backend.quran.application.usecase;

import com.quranhifd.backend.quran.application.port.in.SeedQuranUseCase;
import com.quranhifd.backend.quran.application.port.out.QuranSeedSource;
import com.quranhifd.backend.quran.application.port.out.model.AyahSeedData;
import com.quranhifd.backend.quran.application.port.out.model.SurahSeedData;
import com.quranhifd.backend.quran.domain.model.Ayah;
import com.quranhifd.backend.quran.domain.model.Surah;
import com.quranhifd.backend.quran.domain.repository.AyahRepository;
import com.quranhifd.backend.quran.domain.repository.SurahRepository;
import com.quranhifd.backend.quran.domain.values.AyahContent;
import com.quranhifd.backend.quran.domain.values.AyahId;
import com.quranhifd.backend.quran.domain.values.AyahRankInSurah;
import com.quranhifd.backend.quran.domain.values.PageNumber;
import com.quranhifd.backend.quran.domain.values.SurahAyahCount;
import com.quranhifd.backend.quran.domain.values.SurahId;
import com.quranhifd.backend.quran.domain.values.SurahRank;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Service
public class SeedQuranUseCaseImpl implements SeedQuranUseCase {

    private final QuranSeedSource quranSeedSource;
    private final SurahRepository surahRepository;
    private final AyahRepository ayahRepository;

    public SeedQuranUseCaseImpl(
            QuranSeedSource quranSeedSource,
            SurahRepository surahRepository,
            AyahRepository ayahRepository
    ) {
        this.quranSeedSource = quranSeedSource;
        this.surahRepository = surahRepository;
        this.ayahRepository = ayahRepository;
    }

    @Override
    public void execute() {
        List<SurahSeedData> quran = quranSeedSource.fetchQuran();

        for (SurahSeedData surahData : quran) {
            Surah surah = createSurah(surahData);
            surahRepository.save(surah);

            List<Ayah> ayahs = createAyahs(surah, surahData.ayahs());
            ayahRepository.saveAll(ayahs);
        }
    }

    private Surah createSurah(SurahSeedData data) {
        return new Surah(
                new SurahId(stableUuid("surah:" + data.rank())),
                new SurahRank(data.rank()),
                data.name(),
                new SurahAyahCount(data.ayahs().size())
        );
    }

    private List<Ayah> createAyahs(Surah surah, List<AyahSeedData> ayahData) {
        return ayahData.stream()
                .map(data -> surah.createAyah(
                        new AyahId(stableUuid(
                                "ayah:" + surah.getSurahRank().value() + ":" + data.rankInSurah()
                        )),
                        new AyahContent(data.content()),
                        new AyahRankInSurah(data.rankInSurah()),
                        new PageNumber(data.pageNumber())
                ))
                .toList();
    }

    private UUID stableUuid(String value) {
        return UUID.nameUUIDFromBytes(value.getBytes(StandardCharsets.UTF_8));
    }
}
