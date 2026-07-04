package com.quranhifd.backend.quran.infrastructure.out.persistence.adapter;

import com.quranhifd.backend.quran.application.port.out.ReciterAudioMappingRepository;
import com.quranhifd.backend.quran.application.port.out.model.ReciterAudioMappingData;
import com.quranhifd.backend.quran.infrastructure.out.persistence.entity.CdnReciterMappingEntity;
import com.quranhifd.backend.quran.infrastructure.out.persistence.jpa.CdnReciterMappingJpaRepository;
import org.springframework.stereotype.Repository;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Repository
public class ReciterAudioMappingJpaAdapter implements ReciterAudioMappingRepository {

    private final CdnReciterMappingJpaRepository jpaRepository;

    public ReciterAudioMappingJpaAdapter(CdnReciterMappingJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void saveAll(List<ReciterAudioMappingData> mappings) {
        jpaRepository.saveAll(
                mappings.stream()
                        .map(this::toEntity)
                        .toList()
        );
    }

    private CdnReciterMappingEntity toEntity(ReciterAudioMappingData mapping) {
        CdnReciterMappingEntity entity = new CdnReciterMappingEntity();
        entity.setId(stableUuid(
                mapping.providerCode() + ":" + mapping.reciterId().reciterId()
        ));
        entity.setProviderCode(mapping.providerCode());
        entity.setInternalReciterId(mapping.reciterId().reciterId());
        entity.setExternalReciterId(mapping.externalReciterId());
        entity.setBitrate(mapping.bitrate());
        return entity;
    }

    private UUID stableUuid(String value) {
        return UUID.nameUUIDFromBytes(value.getBytes(StandardCharsets.UTF_8));
    }
}
