package com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.adapter;

import com.quranhifd.backend.quran.application.port.out.RecitationCatalogSource;
import com.quranhifd.backend.quran.application.port.out.model.RecitationSeedData;
import com.quranhifd.backend.quran.infrastructure.out.audio.IslamicNetworkAyahAudioUrlResolver;
import com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.client.IslamicNetworkAudioAvailabilityClient;
import com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.client.IslamicNetworkRecitationClient;
import com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.dto.AudioEditionResponse;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class IslamicNetworkRecitationCatalogAdapter implements RecitationCatalogSource {

    private final IslamicNetworkRecitationClient client;
    private final IslamicNetworkAudioAvailabilityClient availabilityClient;

    public IslamicNetworkRecitationCatalogAdapter(
            IslamicNetworkRecitationClient client,
            IslamicNetworkAudioAvailabilityClient availabilityClient
    ) {
        this.client = client;
        this.availabilityClient = availabilityClient;
    }

    @Override
    public List<RecitationSeedData> fetchRecitations() {
        Map<String, Integer> bitrateByEdition =
                availabilityClient.fetchHighestBitrateByEdition();

        return client.fetchRecitations()
                .stream()
                .map(edition -> toSeedData(
                        edition,
                        bitrateByEdition.get(edition.identifier())
                ))
                .filter(Objects::nonNull)
                .toList();
    }

    private RecitationSeedData toSeedData(
            AudioEditionResponse edition,
            Integer bitrate
    ) {
        if (bitrate == null) {
            return null;
        }

        return new RecitationSeedData(
                IslamicNetworkAyahAudioUrlResolver.PROVIDER_CODE,
                edition.identifier(),
                edition.englishName(),
                edition.name(),
                bitrate
        );
    }
}
