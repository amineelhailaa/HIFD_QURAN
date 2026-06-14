package com.quranhifd.backend.quran.infrastructure.out.persistence.jpa;

import com.quranhifd.backend.quran.infrastructure.out.persistence.entity.CdnReciterMappingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CdnReciterMappingJpaRepository extends JpaRepository<CdnReciterMappingEntity, UUID> {
    Optional<CdnReciterMappingEntity> findByProviderCodeAndInternalReciterId(
            String providerCode,
            UUID internalReciterId
    );
}
