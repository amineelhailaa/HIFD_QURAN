package com.quranhifd.backend.quran.application.usecase;

import com.quranhifd.backend.quran.application.port.in.GetAyahAudioUrlUserCase;
import com.quranhifd.backend.quran.domain.model.Ayah;
import com.quranhifd.backend.quran.domain.repository.AyahRepository;
import com.quranhifd.backend.quran.domain.repository.ReciterRepository;
import com.quranhifd.backend.quran.domain.repository.SurahRepository;
import com.quranhifd.backend.quran.domain.values.AyahId;
import com.quranhifd.backend.quran.domain.values.SurahId;

public class GetAyahAudioUrlUseCaseImpl implements GetAyahAudioUrlUserCase   {
    private final AyahRepository ayahRepository;
    private final SurahRepository surahRepository;
    private final ReciterRepository reciterRepository;

    public GetAyahAudioUrlUseCaseImpl(
            AyahRepository ayahRepository,
            SurahRepository surahRepository,
            ReciterRepository reciterRepository
    ) {
        this.ayahRepository = ayahRepository;
        this.surahRepository = surahRepository;
        this.reciterRepository = reciterRepository;
    }



    public String excute(AyahId ayahId, SurahId surahId){
        Ayah ayah = AyahRepository.getAyahRank
    }

}
