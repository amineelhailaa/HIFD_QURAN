package com.quranhifd.backend.quran.infrastructure.audio;

import com.quranhifd.backend.quran.domain.provider.QuranMetadataProvider;
import com.quranhifd.backend.quran.domain.values.AyahRankInSurah;
import com.quranhifd.backend.quran.domain.values.ReciterId;
import com.quranhifd.backend.quran.domain.values.SurahRank;
import com.quranhifd.backend.quran.infrastructure.out.audio.IslamicNetworkAyahAudioUrlResolver;
import com.quranhifd.backend.quran.infrastructure.out.persistence.entity.CdnReciterMappingEntity;
import com.quranhifd.backend.quran.infrastructure.out.persistence.jpa.CdnReciterMappingJpaRepository;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class IslamicNetworkAyahAudioUrlResolverTest {

    private final CdnReciterMappingJpaRepository reciterMappingRepository =
            mock(CdnReciterMappingJpaRepository.class);
    private final QuranMetadataProvider quranMetadataProvider = mock(QuranMetadataProvider.class);
    private final IslamicNetworkAyahAudioUrlResolver resolver = new IslamicNetworkAyahAudioUrlResolver(
            reciterMappingRepository,
            quranMetadataProvider
    );

    @Test
    void buildsTheProviderUrlWithTheGlobalAyahNumber() {
        ReciterId reciterId = new ReciterId(UUID.randomUUID());
        CdnReciterMappingEntity mapping = new CdnReciterMappingEntity();
        mapping.setExternalReciterId("7");
        mapping.setBitrate(64);
        when(reciterMappingRepository.findByProviderCodeAndInternalReciterId(
                IslamicNetworkAyahAudioUrlResolver.PROVIDER_CODE,
                reciterId.reciterId()
        )).thenReturn(Optional.of(mapping));
        when(quranMetadataProvider.getMaxAyahForSurah(new SurahRank(1))).thenReturn(7);

        Optional<URI> result = resolver.resolve(reciterId, new SurahRank(2), new AyahRankInSurah(255));

        assertEquals(
                Optional.of(URI.create("https://cdn.islamic.network/quran/audio/64/7/262.mp3")),
                result
        );
    }

    @Test
    void returnsEmptyWhenTheReciterHasNoProviderMapping() {
        ReciterId reciterId = new ReciterId(UUID.randomUUID());
        when(reciterMappingRepository.findByProviderCodeAndInternalReciterId(
                IslamicNetworkAyahAudioUrlResolver.PROVIDER_CODE,
                reciterId.reciterId()
        )).thenReturn(Optional.empty());

        assertTrue(resolver.resolve(reciterId, new SurahRank(1), new AyahRankInSurah(1)).isEmpty());
    }
}
