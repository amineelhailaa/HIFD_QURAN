package com.quranhifd.backend.quran.application.usecase;

import com.quranhifd.backend.quran.application.port.in.SeedRecitersUseCase;
import com.quranhifd.backend.quran.application.port.out.RecitationCatalogSource;
import com.quranhifd.backend.quran.application.port.out.ReciterAudioMappingRepository;
import com.quranhifd.backend.quran.application.port.out.model.RecitationSeedData;
import com.quranhifd.backend.quran.application.port.out.model.ReciterAudioMappingData;
import com.quranhifd.backend.quran.domain.model.Reciter;
import com.quranhifd.backend.quran.domain.repository.ReciterRepository;
import com.quranhifd.backend.quran.domain.values.ReciterId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class SeedRecitersUseCaseImpl implements SeedRecitersUseCase {

    private final RecitationCatalogSource recitationCatalogSource;
    private final ReciterRepository reciterRepository;
    private final ReciterAudioMappingRepository audioMappingRepository;

    public SeedRecitersUseCaseImpl(
            RecitationCatalogSource recitationCatalogSource,
            ReciterRepository reciterRepository,
            ReciterAudioMappingRepository audioMappingRepository
    ) {
        this.recitationCatalogSource = recitationCatalogSource;
        this.reciterRepository = reciterRepository;
        this.audioMappingRepository = audioMappingRepository;
    }

    @Override
    @Transactional
    public void execute() {
        List<RecitationSeedData> recitations =
                distinctReciters(recitationCatalogSource.fetchRecitations());
        List<Reciter> reciters = new ArrayList<>();
        List<ReciterAudioMappingData> mappings = new ArrayList<>();

        for (RecitationSeedData recitation : recitations) {
            ReciterId reciterId = new ReciterId(
                    stableUuid("reciter:" + normalize(recitation.name()))
            );

            reciters.add(new Reciter(
                    reciterId,
                    recitation.name(),
                    recitation.displayName()
            ));
            mappings.add(new ReciterAudioMappingData(
                    reciterId,
                    recitation.providerCode(),
                    recitation.externalReciterId(),
                    recitation.bitrate()
            ));
        }

        reciterRepository.saveAll(reciters);
        audioMappingRepository.saveAll(mappings);
    }

    private List<RecitationSeedData> distinctReciters(
            List<RecitationSeedData> recitations
    ) {
        Map<String, RecitationSeedData> recitationsByName = new LinkedHashMap<>();

        for (RecitationSeedData recitation : recitations) {
            recitationsByName.putIfAbsent(
                    normalize(recitation.name()),
                    recitation
            );
        }

        return List.copyOf(recitationsByName.values());
    }

    private String normalize(String value) {
        return value.strip()
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ");
    }

    private UUID stableUuid(String value) {
        return UUID.nameUUIDFromBytes(value.getBytes(StandardCharsets.UTF_8));
    }
}
