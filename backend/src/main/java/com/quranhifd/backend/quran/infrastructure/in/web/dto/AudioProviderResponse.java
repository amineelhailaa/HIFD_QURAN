package com.quranhifd.backend.quran.infrastructure.in.web.dto;

import com.quranhifd.backend.quran.application.dto.AudioProviderResult;

public record AudioProviderResponse(String code, String name) {
    public static AudioProviderResponse from(AudioProviderResult result) {
        return new AudioProviderResponse(result.code(), result.name());
    }
}
