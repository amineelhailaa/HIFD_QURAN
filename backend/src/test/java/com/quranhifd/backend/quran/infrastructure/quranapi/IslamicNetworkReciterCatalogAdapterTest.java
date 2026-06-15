package com.quranhifd.backend.quran.infrastructure.quranapi;

import com.quranhifd.backend.quran.application.port.out.model.ProviderReciterSeedData;
import com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.adapter.IslamicNetworkReciterCatalogAdapter;
import com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.client.IslamicNetworkReciterClient;
import com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.dto.AudioEditionResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class IslamicNetworkReciterCatalogAdapterTest {

    private final IslamicNetworkReciterClient reciterClient =
            mock(IslamicNetworkReciterClient.class);
    private final IslamicNetworkReciterCatalogAdapter adapter =
            new IslamicNetworkReciterCatalogAdapter(reciterClient);

    @Test
    void mapsEveryProviderReciterWithDefaultBitrate() {
        when(reciterClient.fetchProviderReciters()).thenReturn(List.of(
                edition("ar.alafasy", "Alafasy"),
                edition("ar.husary", "Husary")
        ));

        List<ProviderReciterSeedData> result = adapter.fetchProviderReciters();

        assertEquals(2, result.size());
        assertEquals(128, result.get(0).bitrate());
        assertEquals(128, result.get(1).bitrate());
    }

    private AudioEditionResponse edition(String identifier, String name) {
        return new AudioEditionResponse(
                identifier,
                "ar",
                name,
                name,
                "audio",
                "versebyverse",
                null
        );
    }
}
