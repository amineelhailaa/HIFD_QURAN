package com.quranhifd.backend.quran.infrastructure.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.net.URI;
import java.util.UUID;

@Schema(description = "Response containing the audio URL for an Ayah playback")
public record AyahAudioUrlResponse(
        @Schema(description = "Unique identifier of the Ayah", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID ayahId,

        @Schema(description = "Unique identifier of the reciter", example = "987f6543-e89b-12d3-a456-426614174000")
        UUID reciterId,

        @Schema(description = "Direct playback URI to the audio stream", example = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/1.mp3")
        URI audioUrl
) {
}
