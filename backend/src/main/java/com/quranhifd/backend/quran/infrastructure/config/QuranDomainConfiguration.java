package com.quranhifd.backend.quran.infrastructure.config;

import com.quranhifd.backend.quran.domain.factory.AyahFactory;
import com.quranhifd.backend.quran.domain.provider.QuranMetadataProvider;
import com.quranhifd.backend.quran.domain.service.QuranRules;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QuranDomainConfiguration {

    @Bean
    public QuranRules quranRules(QuranMetadataProvider quranMetadataProvider) {
        return new QuranRules(quranMetadataProvider);
    }

    @Bean
    public AyahFactory ayahFactory(QuranRules quranRules) {
        return new AyahFactory(quranRules);
    }
}
