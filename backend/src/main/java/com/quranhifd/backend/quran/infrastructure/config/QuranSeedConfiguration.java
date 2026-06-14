package com.quranhifd.backend.quran.infrastructure.config;

import com.quranhifd.backend.quran.application.port.out.QuranSeedSource;
import com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.adapter.QuranSeedSourceAdapter;
import com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.client.AlquranApiClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class QuranSeedConfiguration {

    @Bean
    public RestClient alQuranRestClient(RestClient.Builder builder) {
        return builder.baseUrl("https://api.alquran.cloud").build();
    }

    @Bean
    public AlquranApiClient alquranApiClient(
            @Qualifier("alQuranRestClient") RestClient alQuranRestClient
    ) {
        return new AlquranApiClient(alQuranRestClient);
    }

    @Bean
    public QuranSeedSource quranSeedSource(AlquranApiClient alquranApiClient) {
        return new QuranSeedSourceAdapter(alquranApiClient);
    }
}
