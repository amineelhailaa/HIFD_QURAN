package com.quranhifd.backend.quran.infrastructure.Adapter;

import com.quranhifd.backend.quran.domain.model.Reciter;
import com.quranhifd.backend.quran.domain.repository.ReciterRepository;
import com.quranhifd.backend.quran.domain.values.ReciterId;
import com.quranhifd.backend.quran.infrastructure.persistence.mapper.ReciterMapper;
import com.quranhifd.backend.quran.infrastructure.persistence.repository.ReciterJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ReciterJpaRepositoryAdapter implements ReciterRepository {

    private final ReciterJpaRepository jpaRepository;
    private final ReciterMapper mapper;

    public ReciterJpaRepositoryAdapter(ReciterJpaRepository jpaRepository, ReciterMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Reciter> findById(ReciterId reciterId) {
        return jpaRepository.findById(reciterId.reciterId())
            .map(entity -> mapper.toDomain(entity));
    }

    @Override
    public List<Reciter> findAll() {
        return jpaRepository.findAll()
            .stream()
            .map(entity -> mapper.toDomain(entity))
            .toList();
    }
}
