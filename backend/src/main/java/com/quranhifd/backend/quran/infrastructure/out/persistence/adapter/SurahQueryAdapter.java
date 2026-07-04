package com.quranhifd.backend.quran.infrastructure.out.persistence.adapter;

import com.quranhifd.backend.quran.application.port.out.SurahQueryPort;
import com.quranhifd.backend.quran.application.port.out.model.AyahProjection;
import com.quranhifd.backend.quran.application.port.out.model.AyahRankProjection;
import com.quranhifd.backend.quran.application.port.out.model.SurahBoundaryProjection;
import com.quranhifd.backend.quran.infrastructure.out.persistence.entity.AyahEntity;
import com.quranhifd.backend.quran.infrastructure.out.persistence.entity.SurahEntity;
import com.quranhifd.backend.quran.infrastructure.out.persistence.jpa.AyahJpaRepository;
import com.quranhifd.backend.quran.infrastructure.out.persistence.jpa.SurahJpaRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class SurahQueryAdapter implements SurahQueryPort {

    private final SurahJpaRepository surahJpaRepository;
    private final AyahJpaRepository ayahJpaRepository;

    public SurahQueryAdapter(SurahJpaRepository surahJpaRepository,
                             AyahJpaRepository ayahJpaRepository) {
        this.surahJpaRepository = surahJpaRepository;
        this.ayahJpaRepository = ayahJpaRepository;
    }

    @Override
    public List<SurahBoundaryProjection> getAllSurahBoundaries() {
        return surahJpaRepository.findAllByOrderByRankAsc().stream()
                .map(s -> new SurahBoundaryProjection(s.getRank(), s.getAyahCount()))
                .toList();
    }

    @Override
    public List<AyahProjection> getAyahsBySurahRankAndRanks(int surahRank, List<Integer> ayahRanksInSurah) {
        SurahEntity surah = surahJpaRepository.findByRank(surahRank).orElse(null);
        if (surah == null) {
            return List.of();
        }

        List<AyahEntity> allAyahs = ayahJpaRepository.findBySurahIdOrderByRankInSurahAsc(surah.getId());
        Map<Integer, AyahEntity> byRank = allAyahs.stream()
                .collect(Collectors.toMap(AyahEntity::getRankInSurah, a -> a));

        List<AyahProjection> results = new ArrayList<>();
        for (Integer rank : ayahRanksInSurah) {
            AyahEntity match = byRank.get(rank);
            if (match != null) {
                results.add(new AyahProjection(surah.getName(), match.getContent()));
            }
        }
        return results;
    }

    @Override
    public List<AyahRankProjection> getAyahRanksBySurahRank(int surahRank) {
        SurahEntity surah = surahJpaRepository.findByRank(surahRank).orElse(null);
        if (surah == null) {
            return List.of();
        }
        return ayahJpaRepository.findBySurahIdOrderByRankInSurahAsc(surah.getId()).stream()
                .map(a -> new AyahRankProjection(surahRank, a.getRankInSurah()))
                .toList();
    }
}
