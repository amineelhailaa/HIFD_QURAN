package com.quranhifd.backend.quran.infrastructure.in.web.dto;

import com.quranhifd.backend.quran.application.dto.AudioProviderResult;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representation of an audio provider supplying Quran recitations")
public record AudioProviderResponse(
        @Schema(description = "Unique short code of the audio provider", example = "islamic-network")
        String code,

        @Schema(description = "Human-readable name of the audio provider", example = "Islamic Network API")
        String name
) {
    public static AudioProviderResponse from(AudioProviderResult result) {
        return new AudioProviderResponse(result.code(), result.name());
    }
}
