package com.quranhifd.backend.quran.infrastructure.out.persistence.adapter;

import com.quranhifd.backend.quran.application.port.out.ReciterLookupPort;
import com.quranhifd.backend.quran.infrastructure.out.persistence.jpa.ReciterJpaRepository;

import java.util.UUID;

public class ReciterLookupAdapter implements ReciterLookupPort {

    private final ReciterJpaRepository reciterJpaRepository;

    public ReciterLookupAdapter(ReciterJpaRepository reciterJpaRepository) {
        this.reciterJpaRepository = reciterJpaRepository;
    }

    @Override
    public boolean existsById(UUID reciterId) {
        return reciterJpaRepository.existsById(reciterId);
    }
}
