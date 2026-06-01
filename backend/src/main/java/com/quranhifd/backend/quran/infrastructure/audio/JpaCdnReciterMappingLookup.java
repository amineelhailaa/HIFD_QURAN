package com.quranhifd.backend.quran.infrastructure.audio;

import com.quranhifd.backend.quran.domain.values.ReciterId;
import com.quranhifd.backend.quran.infrastructure.persistence.entity.CdnReciterMappingEntity;
import com.quranhifd.backend.quran.infrastructure.persistence.repository.CdnReciterMappingJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JpaCdnReciterMappingLookup implements CdnReciterMappingLookup {

    private final CdnReciterMappingJpaRepository jpaRepository;

    public JpaCdnReciterMappingLookup(CdnReciterMappingJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<String> findExternalReciterId(String providerCode, ReciterId reciterId) {
        return jpaRepository.findByProviderCodeAndInternalReciterId(providerCode, reciterId.reciterId())
                .map(CdnReciterMappingEntity::getExternalReciterId);
    }
}
