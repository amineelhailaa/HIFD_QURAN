package com.quranhifd.backend.quran.application.usecase;

import com.quranhifd.backend.quran.application.port.in.SeedRecitersUseCase;
import com.quranhifd.backend.quran.application.port.out.ProviderReciterCatalogSource;
import com.quranhifd.backend.quran.application.port.out.ReciterAudioMappingRepository;
import com.quranhifd.backend.quran.application.port.out.model.ProviderReciterSeedData;
import com.quranhifd.backend.quran.application.port.out.model.ReciterAudioMappingData;
import com.quranhifd.backend.quran.domain.model.Reciter;
import com.quranhifd.backend.quran.domain.repository.ReciterRepository;
import com.quranhifd.backend.quran.domain.values.ReciterId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class SeedRecitersUseCaseImpl implements SeedRecitersUseCase {

    private final ProviderReciterCatalogSource providerReciterCatalogSource;
    private final ReciterRepository reciterRepository;
    private final ReciterAudioMappingRepository audioMappingRepository;

    public SeedRecitersUseCaseImpl(
            ProviderReciterCatalogSource providerReciterCatalogSource,
            ReciterRepository reciterRepository,
            ReciterAudioMappingRepository audioMappingRepository
    ) {
        this.providerReciterCatalogSource = providerReciterCatalogSource;
        this.reciterRepository = reciterRepository;
        this.audioMappingRepository = audioMappingRepository;
    }

    @Override
    @Transactional
    public void execute() {
        List<ProviderReciterSeedData> providerReciters =
                providerReciterCatalogSource.fetchProviderReciters();
        List<Reciter> reciters = new ArrayList<>();
        List<ReciterAudioMappingData> mappings = new ArrayList<>();

        for (ProviderReciterSeedData providerReciter : providerReciters) {
            ReciterId reciterId = new ReciterId(
                    stableUuid(
                            "reciter:"
                                    + providerReciter.providerCode()
                                    + ":"
                                    + providerReciter.externalReciterId()
                    )
            );

            reciters.add(new Reciter(
                    reciterId,
                    providerReciter.name(),
                    providerReciter.displayName()
            ));
            mappings.add(new ReciterAudioMappingData(
                    reciterId,
                    providerReciter.providerCode(),
                    providerReciter.externalReciterId(),
                    providerReciter.bitrate()
            ));
        }

        reciterRepository.saveAll(reciters);
        audioMappingRepository.saveAll(mappings);
    }

    private UUID stableUuid(String value) {
        return UUID.nameUUIDFromBytes(value.getBytes(StandardCharsets.UTF_8));
    }
}
