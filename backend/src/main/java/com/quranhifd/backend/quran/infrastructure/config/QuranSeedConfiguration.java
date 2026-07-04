package com.quranhifd.backend.quran.infrastructure.config;

import com.quranhifd.backend.quran.application.port.out.ProviderReciterCatalogSource;
import com.quranhifd.backend.quran.application.port.out.QuranSeedSource;
import com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.adapter.IslamicNetworkReciterCatalogAdapter;
import com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.adapter.QuranSeedSourceAdapter;
import com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.client.AlquranApiClient;
import com.quranhifd.backend.quran.infrastructure.out.quranapi.alquran.client.IslamicNetworkReciterClient;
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

    @Bean
    public IslamicNetworkReciterClient islamicNetworkReciterClient(
            @Qualifier("alQuranRestClient") RestClient alQuranRestClient
    ) {
        return new IslamicNetworkReciterClient(alQuranRestClient);
    }

    @Bean
    public ProviderReciterCatalogSource providerReciterCatalogSource(
            IslamicNetworkReciterClient client
    ) {
        return new IslamicNetworkReciterCatalogAdapter(client);
    }
}
