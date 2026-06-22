package com.quranhifd.backend.memorization.infrastructure.reference;

import com.quranhifd.backend.memorization.application.exception.QuranReferenceNotFoundException;
import com.quranhifd.backend.memorization.application.port.out.QuranReferencePort;
import com.quranhifd.backend.memorization.application.port.out.model.AyahView;
import com.quranhifd.backend.memorization.application.port.out.model.SurahBoundaryData;
import com.quranhifd.backend.memorization.domain.values.AyahRef;
import com.quranhifd.backend.memorization.domain.values.ReciterId;
import com.quranhifd.backend.quran.application.port.out.AyahAudioUrlResolver;
import com.quranhifd.backend.quran.application.port.out.SurahQueryPort;
import com.quranhifd.backend.quran.domain.repository.ReciterRepository;
import com.quranhifd.backend.quran.domain.values.AyahRankInSurah;
import com.quranhifd.backend.quran.domain.values.SurahRank;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adapter that translates the quran application-layer port into the
 * memorization-specific port. No direct dependency on quran JPA internals.
 */
@Component
public class QuranReferenceAdapter implements QuranReferencePort {

    private final SurahQueryPort surahQueryPort;
    private final ReciterRepository reciterRepository;
    private final AyahAudioUrlResolver audioUrlResolver;

    public QuranReferenceAdapter(SurahQueryPort surahQueryPort,
                                 ReciterRepository reciterRepository,
                                 AyahAudioUrlResolver audioUrlResolver) {
        this.surahQueryPort = surahQueryPort;
        this.reciterRepository = reciterRepository;
        this.audioUrlResolver = audioUrlResolver;
    }

    @Override
    public List<SurahBoundaryData> getAllSurahBoundaries() {
        return surahQueryPort.getAllSurahBoundaries().stream()
                .map(p -> new SurahBoundaryData(p.surahRank(), p.ayahCount()))
                .toList();
    }

    @Override
    public List<AyahView> getAyahsByRefs(ReciterId reciterId, List<AyahRef> refs) {
        com.quranhifd.backend.quran.domain.values.ReciterId quranReciterId =
                new com.quranhifd.backend.quran.domain.values.ReciterId(reciterId.value());

        return refs.stream()
                .map(ref -> {
                    var projections = surahQueryPort.getAyahsBySurahRankAndRanks(
                            ref.surahRank(), List.of(ref.ayahRankInSurah()));
                    if (projections.isEmpty()) {
                        throw new QuranReferenceNotFoundException(ref);
                    }
                    var p = projections.get(0);
                    Optional<URI> audioUrl = audioUrlResolver.resolve(
                            quranReciterId,
                            new SurahRank(ref.surahRank()),
                            new AyahRankInSurah(ref.ayahRankInSurah()));
                    return new AyahView(p.surahName(), p.ayahContent(), audioUrl);
                })
                .toList();
    }

    @Override
    public List<AyahRef> getAyahRefsBySurahRank(int surahRank) {
        return surahQueryPort.getAyahRanksBySurahRank(surahRank).stream()
                .map(p -> new AyahRef(p.surahRank(), p.ayahRankInSurah()))
                .toList();
    }

    @Override
    public boolean reciterExists(UUID reciterId) {
        return reciterRepository.findById(
                new com.quranhifd.backend.quran.domain.values.ReciterId(reciterId)).isPresent();
    }
}
