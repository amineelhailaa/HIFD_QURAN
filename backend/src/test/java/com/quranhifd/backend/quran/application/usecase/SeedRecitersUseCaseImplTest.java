package com.quranhifd.backend.quran.application.usecase;

import com.quranhifd.backend.quran.application.port.out.ProviderReciterCatalogSource;
import com.quranhifd.backend.quran.application.port.out.ReciterAudioMappingRepository;
import com.quranhifd.backend.quran.application.port.out.model.ProviderReciterSeedData;
import com.quranhifd.backend.quran.application.port.out.model.ReciterAudioMappingData;
import com.quranhifd.backend.quran.domain.model.Reciter;
import com.quranhifd.backend.quran.domain.repository.ReciterRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SeedRecitersUseCaseImplTest {

    private final ProviderReciterCatalogSource catalogSource =
            mock(ProviderReciterCatalogSource.class);
    private final ReciterRepository reciterRepository =
            mock(ReciterRepository.class);
    private final ReciterAudioMappingRepository mappingRepository =
            mock(ReciterAudioMappingRepository.class);
    private final SeedRecitersUseCaseImpl useCase = new SeedRecitersUseCaseImpl(
            catalogSource,
            reciterRepository,
            mappingRepository
    );

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void preservesDuplicateNamesAndUsesProviderIdentityForIds() {
        when(catalogSource.fetchProviderReciters()).thenReturn(List.of(
                new ProviderReciterSeedData(
                        "islamic-network",
                        "ar.husary",
                        "Mahmoud Khalil Al-Husary",
                        "Mahmoud Khalil Al-Husary",
                        128
                ),
                new ProviderReciterSeedData(
                        "islamic-network",
                        "ar.husarymujawwad",
                        "Mahmoud Khalil Al-Husary",
                        "Mahmoud Khalil Al-Husary",
                        128
                )
        ));

        useCase.execute();

        ArgumentCaptor<List> recitersCaptor = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<List> mappingsCaptor = ArgumentCaptor.forClass(List.class);
        verify(reciterRepository).saveAll(recitersCaptor.capture());
        verify(mappingRepository).saveAll(mappingsCaptor.capture());

        List<Reciter> reciters = recitersCaptor.getValue();
        List<ReciterAudioMappingData> mappings = mappingsCaptor.getValue();

        assertEquals(2, reciters.size());
        assertEquals(2, mappings.size());
        assertEquals(reciters.get(0).getReciterName(), reciters.get(1).getReciterName());
        assertNotEquals(
                reciters.get(0).getReciterId(),
                reciters.get(1).getReciterId()
        );
        assertEquals(
                stableUuid("reciter:islamic-network:ar.husary"),
                reciters.get(0).getReciterId().reciterId()
        );
        assertEquals(
                stableUuid("reciter:islamic-network:ar.husarymujawwad"),
                reciters.get(1).getReciterId().reciterId()
        );
    }

    private UUID stableUuid(String value) {
        return UUID.nameUUIDFromBytes(value.getBytes(StandardCharsets.UTF_8));
    }
}
