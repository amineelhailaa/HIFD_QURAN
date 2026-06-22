package com.quranhifd.backend.quran.infrastructure.config;

import com.quranhifd.backend.quran.application.port.in.FetchAyahAudioUrlUseCase;
import com.quranhifd.backend.quran.application.port.in.GetAyahByReferenceUseCase;
import com.quranhifd.backend.quran.application.port.in.GetAyahUseCase;
import com.quranhifd.backend.quran.application.port.in.GetSurahDetailsUseCase;
import com.quranhifd.backend.quran.application.port.in.ListAudioProvidersUseCase;
import com.quranhifd.backend.quran.application.port.in.ListAyahsByPageUseCase;
import com.quranhifd.backend.quran.application.port.in.ListRecitersUseCase;
import com.quranhifd.backend.quran.application.port.in.ListSurahsUseCase;
import com.quranhifd.backend.quran.application.port.in.SearchAyahsUseCase;
import com.quranhifd.backend.quran.application.port.in.SeedQuranUseCase;
import com.quranhifd.backend.quran.application.port.in.SeedRecitersUseCase;
import com.quranhifd.backend.quran.application.port.out.AudioProviderCatalogPort;
import com.quranhifd.backend.quran.application.port.out.AyahAudioUrlResolver;
import com.quranhifd.backend.quran.application.port.out.ProviderReciterCatalogSource;
import com.quranhifd.backend.quran.application.port.out.QuranSeedSource;
import com.quranhifd.backend.quran.application.port.out.ReciterAudioMappingRepository;
import com.quranhifd.backend.quran.application.port.out.ReciterLookupPort;
import com.quranhifd.backend.quran.application.usecase.FetchAyahAudioUrlUseCaseImpl;
import com.quranhifd.backend.quran.application.usecase.GetAyahByReferenceUseCaseImpl;
import com.quranhifd.backend.quran.application.usecase.GetAyahUseCaseImpl;
import com.quranhifd.backend.quran.application.usecase.GetSurahDetailsUseCaseImpl;
import com.quranhifd.backend.quran.application.usecase.ListAudioProvidersUseCaseImpl;
import com.quranhifd.backend.quran.application.usecase.ListAyahsByPageUseCaseImpl;
import com.quranhifd.backend.quran.application.usecase.ListRecitersUseCaseImpl;
import com.quranhifd.backend.quran.application.usecase.ListSurahsUseCaseImpl;
import com.quranhifd.backend.quran.application.usecase.SearchAyahsUseCaseImpl;
import com.quranhifd.backend.quran.application.usecase.SeedQuranUseCaseImpl;
import com.quranhifd.backend.quran.application.usecase.SeedRecitersUseCaseImpl;
import com.quranhifd.backend.quran.domain.repository.AyahRepository;
import com.quranhifd.backend.quran.domain.repository.ReciterRepository;
import com.quranhifd.backend.quran.domain.repository.SurahRepository;
import com.quranhifd.backend.quran.infrastructure.out.persistence.adapter.ReciterLookupAdapter;
import com.quranhifd.backend.quran.infrastructure.out.persistence.jpa.ReciterJpaRepository;
import com.quranhifd.backend.quran.infrastructure.transaction.TransactionalSeedRecitersUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QuranUseCaseConfiguration {

    @Bean
    public FetchAyahAudioUrlUseCase fetchAyahAudioUrlUseCase(
            AyahRepository ayahRepository,
            SurahRepository surahRepository,
            ReciterRepository reciterRepository,
            AyahAudioUrlResolver audioUrlResolver
    ) {
        return new FetchAyahAudioUrlUseCaseImpl(
                ayahRepository,
                surahRepository,
                reciterRepository,
                audioUrlResolver
        );
    }

    @Bean
    public GetAyahUseCase getAyahUseCase(AyahRepository ayahRepository, SurahRepository surahRepository) {
        return new GetAyahUseCaseImpl(ayahRepository, surahRepository);
    }

    @Bean
    public GetAyahByReferenceUseCase getAyahByReferenceUseCase(
            AyahRepository ayahRepository,
            SurahRepository surahRepository
    ) {
        return new GetAyahByReferenceUseCaseImpl(ayahRepository, surahRepository);
    }

    @Bean
    public GetSurahDetailsUseCase getSurahDetailsUseCase(
            SurahRepository surahRepository,
            AyahRepository ayahRepository
    ) {
        return new GetSurahDetailsUseCaseImpl(surahRepository, ayahRepository);
    }

    @Bean
    public ListSurahsUseCase listSurahsUseCase(SurahRepository surahRepository) {
        return new ListSurahsUseCaseImpl(surahRepository);
    }

    @Bean
    public ListRecitersUseCase listRecitersUseCase(ReciterRepository reciterRepository) {
        return new ListRecitersUseCaseImpl(reciterRepository);
    }

    @Bean
    public ListAyahsByPageUseCase listAyahsByPageUseCase(AyahRepository ayahRepository) {
        return new ListAyahsByPageUseCaseImpl(ayahRepository);
    }

    @Bean
    public SearchAyahsUseCase searchAyahsUseCase(AyahRepository ayahRepository) {
        return new SearchAyahsUseCaseImpl(ayahRepository);
    }

    @Bean
    public ListAudioProvidersUseCase listAudioProvidersUseCase(AudioProviderCatalogPort catalogPort) {
        return new ListAudioProvidersUseCaseImpl(catalogPort);
    }

    @Bean
    public SeedQuranUseCase seedQuranUseCase(
            QuranSeedSource quranSeedSource,
            SurahRepository surahRepository,
            AyahRepository ayahRepository
    ) {
        return new SeedQuranUseCaseImpl(quranSeedSource, surahRepository, ayahRepository);
    }

    @Bean
    public SeedRecitersUseCase seedRecitersUseCase(
            ProviderReciterCatalogSource providerReciterCatalogSource,
            ReciterRepository reciterRepository,
            ReciterAudioMappingRepository audioMappingRepository
    ) {
        SeedRecitersUseCase delegate = new SeedRecitersUseCaseImpl(
                providerReciterCatalogSource,
                reciterRepository,
                audioMappingRepository
        );
        return new TransactionalSeedRecitersUseCase(delegate);
    }

    @Bean
    public ReciterLookupPort reciterLookupPort(ReciterJpaRepository reciterJpaRepository) {
        return new ReciterLookupAdapter(reciterJpaRepository);
    }
}
