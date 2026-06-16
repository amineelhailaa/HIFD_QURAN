package com.quranhifd.backend.quran.application.port.out.model;

public record ProviderReciterSeedData(
        String providerCode,
        String externalReciterId,
        String name,
        String displayName,
        int bitrate
) {
}
