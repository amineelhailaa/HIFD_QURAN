package com.quranhifd.backend.quran.application.port.out;

import java.net.URI;
import java.util.Optional;
import java.util.UUID;

public interface AyahAudioReferencePort {
    Optional<URI> resolve(UUID reciterId, int surahRank, int ayahRankInSurah);
}
