package com.quranhifd.backend.quran.infrastructure.audio;

import com.quranhifd.backend.quran.application.port.out.AyahAudioUrlResolver;
import com.quranhifd.backend.quran.domain.provider.QuranMetadataProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(IslamicNetworkAudioProperties.class)
public class IslamicNetworkAudioConfiguration {

    @Bean
    @ConditionalOnProperty(name = "audio.provider", havingValue = "islamic-network", matchIfMissing = true)
    public AyahAudioUrlResolver islamicNetworkAyahAudioUrlResolver(
            CdnReciterMappingLookup reciterMappingLookup,
            QuranMetadataProvider quranMetadataProvider,
            IslamicNetworkAudioProperties properties
    ) {
        return new IslamicNetworkAyahAudioUrlResolver(reciterMappingLookup, quranMetadataProvider, properties);
    }
}
