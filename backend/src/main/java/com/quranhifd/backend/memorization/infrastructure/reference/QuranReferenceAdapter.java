package com.quranhifd.backend.memorization.infrastructure.reference;

import com.quranhifd.backend.memorization.application.exception.QuranReferenceNotFoundException;
import com.quranhifd.backend.memorization.application.port.out.QuranReferencePort;
import com.quranhifd.backend.memorization.application.port.out.model.AyahView;
import com.quranhifd.backend.memorization.application.port.out.model.SurahBoundaryData;
import com.quranhifd.backend.memorization.domain.values.AyahRef;
import com.quranhifd.backend.quran.application.port.out.SurahQueryPort;
import com.quranhifd.backend.quran.application.port.out.model.AyahRankProjection;
import com.quranhifd.backend.quran.application.port.out.model.SurahBoundaryProjection;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adapter that translates the quran application-layer port into the
 * memorization-specific port. No direct dependency on quran JPA internals.
 */
@Component
public class QuranReferenceAdapter implements QuranReferencePort {

    private final SurahQueryPort surahQueryPort;

    public QuranReferenceAdapter(SurahQueryPort surahQueryPort) {
        this.surahQueryPort = surahQueryPort;
    }

    @Override
    public List<SurahBoundaryData> getAllSurahBoundaries() {
        return surahQueryPort.getAllSurahBoundaries().stream()
                .map(p -> new SurahBoundaryData(p.surahRank(), p.ayahCount()))
                .toList();
    }

    @Override
    public List<AyahView> getAyahsByRefs(List<AyahRef> refs) {
        return refs.stream()
                .map(ref -> {
                    var projections = surahQueryPort.getAyahsBySurahRankAndRanks(
                            ref.surahRank(), List.of(ref.ayahRankInSurah()));
                    if (projections.isEmpty()) {
                        throw new QuranReferenceNotFoundException(ref);
                    }
                    var p = projections.get(0);
                    return new AyahView(p.surahName(), p.ayahContent(), Optional.empty());
                })
                .toList();
    }

    @Override
    public List<AyahRef> getAyahRefsBySurahRank(int surahRank) {
        return surahQueryPort.getAyahRanksBySurahRank(surahRank).stream()
                .map(p -> new AyahRef(p.surahRank(), p.ayahRankInSurah()))
                .toList();
    }
}
