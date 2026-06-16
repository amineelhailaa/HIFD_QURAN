package com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.adapter;

import com.quranhifd.backend.quran.application.port.out.ProviderReciterCatalogSource;
import com.quranhifd.backend.quran.application.port.out.model.ProviderReciterSeedData;
import com.quranhifd.backend.quran.infrastructure.out.audio.IslamicNetworkAyahAudioUrlResolver;
import com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.client.IslamicNetworkReciterClient;
import com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.dto.AudioEditionResponse;

import java.util.List;

public class IslamicNetworkReciterCatalogAdapter implements ProviderReciterCatalogSource {

    private static final int DEFAULT_BITRATE = 128;

    private final IslamicNetworkReciterClient client;

    public IslamicNetworkReciterCatalogAdapter(IslamicNetworkReciterClient client) {
        this.client = client;
    }

    @Override
    public List<ProviderReciterSeedData> fetchProviderReciters() {
        return client.fetchProviderReciters()
                .stream()
                .map(this::toSeedData)
                .toList();
    }

    private ProviderReciterSeedData toSeedData(AudioEditionResponse edition) {
        return new ProviderReciterSeedData(
                IslamicNetworkAyahAudioUrlResolver.PROVIDER_CODE,
                edition.identifier(),
                edition.englishName(),
                edition.name(),
                DEFAULT_BITRATE
        );
    }
}
