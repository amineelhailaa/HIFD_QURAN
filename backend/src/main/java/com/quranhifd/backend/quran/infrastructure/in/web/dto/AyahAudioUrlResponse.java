package com.quranhifd.backend.quran.infrastructure.in.web.dto;

import java.net.URI;
import java.util.UUID;

public record AyahAudioUrlResponse(
        UUID ayahId,
        UUID reciterId,
        URI audioUrl
) {
}
