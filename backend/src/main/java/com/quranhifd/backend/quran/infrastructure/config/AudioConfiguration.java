package com.quranhifd.backend.quran.infrastructure.config;

import com.quranhifd.backend.quran.application.port.out.AudioProviderCatalogPort;
import com.quranhifd.backend.quran.application.port.out.AyahAudioReferencePort;
import com.quranhifd.backend.quran.application.port.out.AyahAudioUrlResolver;
import com.quranhifd.backend.quran.domain.provider.QuranMetadataProvider;
import com.quranhifd.backend.quran.infrastructure.out.audio.AyahAudioReferenceAdapter;
import com.quranhifd.backend.quran.infrastructure.out.audio.ConfiguredAudioProviderCatalogAdapter;
import com.quranhifd.backend.quran.infrastructure.out.audio.IslamicNetworkAyahAudioUrlResolver;
import com.quranhifd.backend.quran.infrastructure.out.persistence.jpa.CdnReciterMappingJpaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AudioConfiguration {

    @Bean
    public AyahAudioUrlResolver ayahAudioUrlResolver(
            @Value("${audio.provider}") String provider,
            CdnReciterMappingJpaRepository reciterMappingRepository,
            QuranMetadataProvider quranMetadataProvider
    ) {
        return switch (provider) {
            case IslamicNetworkAyahAudioUrlResolver.PROVIDER_CODE ->
                    new IslamicNetworkAyahAudioUrlResolver(reciterMappingRepository, quranMetadataProvider);
            default -> throw new IllegalArgumentException("Unsupported audio provider: " + provider);
        };
    }

    @Bean
    public AyahAudioReferencePort ayahAudioReferencePort(AyahAudioUrlResolver ayahAudioUrlResolver) {
        return new AyahAudioReferenceAdapter(ayahAudioUrlResolver);
    }

    @Bean
    public AudioProviderCatalogPort audioProviderCatalogPort() {
        return new ConfiguredAudioProviderCatalogAdapter();
    }
}
