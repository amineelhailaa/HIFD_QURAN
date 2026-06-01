package com.quranhifd.backend.quran.infrastructure.audio;

import com.quranhifd.backend.quran.application.port.out.AyahAudioUrlResolver;
import com.quranhifd.backend.quran.domain.provider.QuranMetadataProvider;
import com.quranhifd.backend.quran.domain.values.AyahRankInSurah;
import com.quranhifd.backend.quran.domain.values.ReciterId;
import com.quranhifd.backend.quran.domain.values.SurahRank;

import java.net.URI;
import java.util.Optional;

public class IslamicNetworkAyahAudioUrlResolver implements AyahAudioUrlResolver {

    static final String PROVIDER_CODE = "islamic-network";

    private final CdnReciterMappingLookup reciterMappingLookup;
    private final QuranMetadataProvider quranMetadataProvider;
    private final URI baseUrl;

    public IslamicNetworkAyahAudioUrlResolver(
            CdnReciterMappingLookup reciterMappingLookup,
            QuranMetadataProvider quranMetadataProvider,
            IslamicNetworkAudioProperties properties
    ) {
        this.reciterMappingLookup = reciterMappingLookup;
        this.quranMetadataProvider = quranMetadataProvider;
        this.baseUrl = properties.baseUrl();
    }

    @Override
    public Optional<URI> resolve(ReciterId reciterId, SurahRank surahRank, AyahRankInSurah ayahRankInSurah) {
        return reciterMappingLookup.findExternalReciterId(PROVIDER_CODE, reciterId)
                .map(externalReciterId -> buildUri(externalReciterId, globalAyahNumber(surahRank, ayahRankInSurah)));
    }

    private URI buildUri(String externalReciterId, int globalAyahNumber) {
        String normalizedBaseUrl = baseUrl.toString().replaceAll("/+$", "");
        return URI.create(normalizedBaseUrl + "/" + externalReciterId + "/" + globalAyahNumber + ".mp3");
    }

    private int globalAyahNumber(SurahRank surahRank, AyahRankInSurah ayahRankInSurah) {
        int globalAyahNumber = ayahRankInSurah.value();
        for (int rank = 1; rank < surahRank.value(); rank++) {
            globalAyahNumber += quranMetadataProvider.getMaxAyahForSurah(new SurahRank(rank));
        }
        return globalAyahNumber;
    }
}
