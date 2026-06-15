package com.quranhifd.backend.quran.infrastructure.out.persistence.adapter;

import com.quranhifd.backend.quran.domain.model.Reciter;
import com.quranhifd.backend.quran.domain.repository.ReciterRepository;
import com.quranhifd.backend.quran.domain.values.ReciterId;
import com.quranhifd.backend.quran.infrastructure.out.persistence.mapper.ReciterMapper;
import com.quranhifd.backend.quran.infrastructure.out.persistence.jpa.ReciterJpaRepository;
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
    public List<Reciter> saveAll(List<Reciter> reciters) {
        return jpaRepository.saveAll(
                        reciters.stream()
                                .map(mapper::toEntity)
                                .toList()
                )
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Reciter> findById(ReciterId reciterId) {
        return jpaRepository.findById(reciterId.reciterId())
            .map(entity -> mapper.toDomain(entity));
    }

    @Override
    public List<Reciter> findAll() {
        return jpaRepository.findAllByOrderByNameAsc()
            .stream()
            .map(entity -> mapper.toDomain(entity))
            .toList();
    }
}
