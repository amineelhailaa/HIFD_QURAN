package com.quranhifd.backend.quran.application.usecase;

import com.quranhifd.backend.quran.application.dto.AudioProviderResult;
import com.quranhifd.backend.quran.application.port.in.ListAudioProvidersUseCase;
import com.quranhifd.backend.quran.infrastructure.out.audio.IslamicNetworkAyahAudioUrlResolver;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListAudioProvidersUseCaseImpl implements ListAudioProvidersUseCase {

    @Override
    public List<AudioProviderResult> execute() {
        return List.of(
                new AudioProviderResult(IslamicNetworkAyahAudioUrlResolver.PROVIDER_CODE, "Islamic Network")
        );
    }
}
