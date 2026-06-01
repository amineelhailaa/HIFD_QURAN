package com.quranhifd.backend.quran.infrastructure.audio;

import com.quranhifd.backend.quran.domain.values.ReciterId;
import com.quranhifd.backend.quran.infrastructure.persistence.entity.CdnReciterMappingEntity;
import com.quranhifd.backend.quran.infrastructure.persistence.repository.CdnReciterMappingJpaRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JpaCdnReciterMappingLookupTest {

    @Test
    void hidesJpaAndReturnsTheExternalReciterId() {
        CdnReciterMappingJpaRepository jpaRepository = mock(CdnReciterMappingJpaRepository.class);
        JpaCdnReciterMappingLookup lookup = new JpaCdnReciterMappingLookup(jpaRepository);
        ReciterId reciterId = new ReciterId(UUID.randomUUID());
        CdnReciterMappingEntity entity = new CdnReciterMappingEntity();
        entity.setExternalReciterId("ar.alafasy");

        when(jpaRepository.findByProviderCodeAndInternalReciterId("islamic-network", reciterId.reciterId()))
                .thenReturn(Optional.of(entity));

        assertEquals(Optional.of("ar.alafasy"), lookup.findExternalReciterId("islamic-network", reciterId));
    }
}
