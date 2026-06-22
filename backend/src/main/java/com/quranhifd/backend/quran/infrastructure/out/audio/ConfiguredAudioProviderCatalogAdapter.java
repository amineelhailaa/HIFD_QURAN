package com.quranhifd.backend.quran.infrastructure.out.audio;

import com.quranhifd.backend.quran.application.dto.AudioProviderResult;
import com.quranhifd.backend.quran.application.port.out.AudioProviderCatalogPort;

import java.util.List;

public class ConfiguredAudioProviderCatalogAdapter implements AudioProviderCatalogPort {

    @Override
    public List<AudioProviderResult> listProviders() {
        return List.of(
                new AudioProviderResult(IslamicNetworkAyahAudioUrlResolver.PROVIDER_CODE, "Islamic Network")
        );
    }
}
