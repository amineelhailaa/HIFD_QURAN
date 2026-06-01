package com.quranhifd.backend.quran.infrastructure.audio;

import com.quranhifd.backend.quran.domain.provider.QuranMetadataProvider;
import com.quranhifd.backend.quran.domain.values.AyahRankInSurah;
import com.quranhifd.backend.quran.domain.values.ReciterId;
import com.quranhifd.backend.quran.domain.values.SurahRank;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class IslamicNetworkAyahAudioUrlResolverTest {

    private final CdnReciterMappingLookup reciterMappingLookup = mock(CdnReciterMappingLookup.class);
    private final QuranMetadataProvider quranMetadataProvider = mock(QuranMetadataProvider.class);
    private final IslamicNetworkAyahAudioUrlResolver resolver = new IslamicNetworkAyahAudioUrlResolver(
            reciterMappingLookup,
            quranMetadataProvider,
            new IslamicNetworkAudioProperties(URI.create("https://cdn.islamic.network/quran/audio/128/"))
    );

    @Test
    void buildsTheProviderUrlWithTheGlobalAyahNumber() {
        ReciterId reciterId = new ReciterId(UUID.randomUUID());
        when(reciterMappingLookup.findExternalReciterId(IslamicNetworkAyahAudioUrlResolver.PROVIDER_CODE, reciterId))
                .thenReturn(Optional.of("7"));
        when(quranMetadataProvider.getMaxAyahForSurah(new SurahRank(1))).thenReturn(7);

        Optional<URI> result = resolver.resolve(reciterId, new SurahRank(2), new AyahRankInSurah(255));

        assertEquals(
                Optional.of(URI.create("https://cdn.islamic.network/quran/audio/128/7/262.mp3")),
                result
        );
    }

    @Test
    void returnsEmptyWhenTheReciterHasNoProviderMapping() {
        ReciterId reciterId = new ReciterId(UUID.randomUUID());
        when(reciterMappingLookup.findExternalReciterId(IslamicNetworkAyahAudioUrlResolver.PROVIDER_CODE, reciterId))
                .thenReturn(Optional.empty());

        assertTrue(resolver.resolve(reciterId, new SurahRank(1), new AyahRankInSurah(1)).isEmpty());
    }
}
