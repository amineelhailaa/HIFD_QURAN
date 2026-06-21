package com.quranhifd.backend.memorization.infrastructure.out.persistence.adapter;

import com.quranhifd.backend.memorization.domain.model.Streak;
import com.quranhifd.backend.memorization.domain.repository.StreakRepository;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.entity.StreakEntity;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.jpa.StreakJpaRepository;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.mapper.StreakMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class StreakRepositoryAdapter implements StreakRepository {

    private final StreakJpaRepository jpaRepository;
    private final StreakMapper mapper;

    public StreakRepositoryAdapter(StreakJpaRepository jpaRepository, StreakMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Streak save(Streak streak) {
        StreakEntity entity = jpaRepository.save(mapper.toEntity(streak));
        return mapper.toDomain(entity);
    }

    @Override
    public Optional<Streak> findByStudentId(StudentId studentId) {
        return jpaRepository.findById(studentId.value()).map(mapper::toDomain);
    }
}
