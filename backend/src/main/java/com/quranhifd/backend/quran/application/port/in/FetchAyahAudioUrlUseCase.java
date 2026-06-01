package com.quranhifd.backend.quran.application.port.in;

import com.quranhifd.backend.quran.domain.values.AyahId;
import com.quranhifd.backend.quran.domain.values.ReciterId;

import java.net.URI;
import java.util.Optional;

public interface FetchAyahAudioUrlUseCase {
    Optional<URI> execute(ReciterId reciterId, AyahId ayahId);
}
