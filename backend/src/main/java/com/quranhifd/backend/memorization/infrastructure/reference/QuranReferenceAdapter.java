package com.quranhifd.backend.memorization.infrastructure.reference;

import com.quranhifd.backend.memorization.application.exception.QuranReferenceNotFoundException;
import com.quranhifd.backend.memorization.application.port.out.QuranReferencePort;
import com.quranhifd.backend.memorization.application.port.out.model.AyahView;
import com.quranhifd.backend.memorization.application.port.out.model.SurahBoundaryData;
import com.quranhifd.backend.memorization.domain.values.AyahRef;
import com.quranhifd.backend.memorization.domain.values.ReciterId;
import com.quranhifd.backend.quran.application.port.out.AyahAudioReferencePort;
import com.quranhifd.backend.quran.application.port.out.ReciterLookupPort;
import com.quranhifd.backend.quran.application.port.out.SurahQueryPort;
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
    private final ReciterLookupPort reciterLookupPort;
    private final AyahAudioReferencePort audioReferencePort;

    public QuranReferenceAdapter(SurahQueryPort surahQueryPort,
                                 ReciterLookupPort reciterLookupPort,
                                 AyahAudioReferencePort audioReferencePort) {
        this.surahQueryPort = surahQueryPort;
        this.reciterLookupPort = reciterLookupPort;
        this.audioReferencePort = audioReferencePort;
    }

    @Override
    public List<SurahBoundaryData> getAllSurahBoundaries() {
        return surahQueryPort.getAllSurahBoundaries().stream()
                .map(p -> new SurahBoundaryData(p.surahRank(), p.ayahCount()))
                .toList();
    }

    @Override
    public List<AyahView> getAyahsByRefs(ReciterId reciterId, List<AyahRef> refs) {
        return refs.stream()
                .map(ref -> {
                    var projections = surahQueryPort.getAyahsBySurahRankAndRanks(
                            ref.surahRank(), List.of(ref.ayahRankInSurah()));
                    if (projections.isEmpty()) {
                        throw new QuranReferenceNotFoundException(ref);
                    }
                    var p = projections.get(0);
                    Optional<URI> audioUrl = audioReferencePort.resolve(
                            reciterId.value(),
                            ref.surahRank(),
                            ref.ayahRankInSurah());
                    return new AyahView(
                            ref.surahRank(),
                            ref.ayahRankInSurah(),
                            p.surahName(),
                            p.ayahContent(),
                            audioUrl
                    );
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
        return reciterLookupPort.existsById(reciterId);
    }
}
