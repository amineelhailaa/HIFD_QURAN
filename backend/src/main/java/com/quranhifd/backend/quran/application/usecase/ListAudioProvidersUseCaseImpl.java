package com.quranhifd.backend.quran.application.usecase;

import com.quranhifd.backend.quran.application.dto.AudioProviderResult;
import com.quranhifd.backend.quran.application.port.in.ListAudioProvidersUseCase;
import com.quranhifd.backend.quran.application.port.out.AudioProviderCatalogPort;

import java.util.List;

public class ListAudioProvidersUseCaseImpl implements ListAudioProvidersUseCase {

    private final AudioProviderCatalogPort catalogPort;

    public ListAudioProvidersUseCaseImpl(AudioProviderCatalogPort catalogPort) {
        this.catalogPort = catalogPort;
    }

    @Override
    public List<AudioProviderResult> execute() {
        return catalogPort.listProviders();
    }
}
