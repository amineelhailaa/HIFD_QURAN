package com.quranhifd.backend.quran.infrastructure.out.audio;

import com.quranhifd.backend.quran.application.port.out.AyahAudioUrlResolver;
import com.quranhifd.backend.quran.domain.provider.QuranMetadataProvider;
import com.quranhifd.backend.quran.domain.values.AyahRankInSurah;
import com.quranhifd.backend.quran.domain.values.ReciterId;
import com.quranhifd.backend.quran.domain.values.SurahRank;
import com.quranhifd.backend.quran.infrastructure.out.persistence.entity.CdnReciterMappingEntity;
import com.quranhifd.backend.quran.infrastructure.out.persistence.jpa.CdnReciterMappingJpaRepository;

import java.net.URI;
import java.util.Optional;

public class IslamicNetworkAyahAudioUrlResolver implements AyahAudioUrlResolver {

    public static final String PROVIDER_CODE = "islamic-network";
    private static final URI BASE_URL = URI.create("https://cdn.islamic.network/quran/audio/128");

    private final CdnReciterMappingJpaRepository reciterMappingRepository;
    private final QuranMetadataProvider quranMetadataProvider;

    public IslamicNetworkAyahAudioUrlResolver(
            CdnReciterMappingJpaRepository reciterMappingRepository,
            QuranMetadataProvider quranMetadataProvider
    ) {
        this.reciterMappingRepository = reciterMappingRepository;
        this.quranMetadataProvider = quranMetadataProvider;
    }

    @Override
    public Optional<URI> resolve(ReciterId reciterId, SurahRank surahRank, AyahRankInSurah ayahRankInSurah) {
        return reciterMappingRepository
                .findByProviderCodeAndInternalReciterId(PROVIDER_CODE, reciterId.reciterId())
                .map(CdnReciterMappingEntity::getExternalReciterId)
                .map(externalReciterId -> buildUri(externalReciterId, globalAyahNumber(surahRank, ayahRankInSurah)));
    }

    private URI buildUri(String externalReciterId, int globalAyahNumber) {
        return URI.create(BASE_URL + "/" + externalReciterId + "/" + globalAyahNumber + ".mp3");
    }

    private int globalAyahNumber(SurahRank surahRank, AyahRankInSurah ayahRankInSurah) {
        int globalAyahNumber = ayahRankInSurah.value();
        for (int rank = 1; rank < surahRank.value(); rank++) {
            globalAyahNumber += quranMetadataProvider.getMaxAyahForSurah(new SurahRank(rank));
        }
        return globalAyahNumber;
    }
}
