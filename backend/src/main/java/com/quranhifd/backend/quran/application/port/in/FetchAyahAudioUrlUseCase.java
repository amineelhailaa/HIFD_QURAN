package com.quranhifd.backend.quran.application.port.in;

import java.net.URI;
import java.util.Optional;
import java.util.UUID;

public interface FetchAyahAudioUrlUseCase {
    Optional<URI> execute(UUID reciterId, UUID ayahId);
}