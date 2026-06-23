package com.quranhifd.backend.memorization.infrastructure.out.persistence.adapter;

import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.repository.PlanRepository;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.entity.AyahProgressEntity;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.entity.PlanEntity;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.jpa.AyahProgressJpaRepository;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.jpa.PlanJpaRepository;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.mapper.PlanMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class PlanRepositoryAdapter implements PlanRepository {

    private final PlanJpaRepository jpaRepository;
    private final AyahProgressJpaRepository ayahProgressJpaRepository;
    private final PlanMapper mapper;

    public PlanRepositoryAdapter(PlanJpaRepository jpaRepository,
                                 AyahProgressJpaRepository ayahProgressJpaRepository,
                                 PlanMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.ayahProgressJpaRepository = ayahProgressJpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Plan save(Plan plan) {
        PlanEntity entity = mapper.toEntity(plan);
        entity = jpaRepository.save(entity);

        List<AyahProgressEntity> newProgress = mapper.toProgressEntities(plan);
        List<AyahProgressEntity> existing = ayahProgressJpaRepository.findByPlanId(plan.getId().id());

        Set<AyahProgressEntity.AyahProgressId> newIds = newProgress.stream()
                .map(e -> new AyahProgressEntity.AyahProgressId(e.getPlanId(), e.getSurahRank(), e.getAyahRank()))
                .collect(Collectors.toSet());

        Set<AyahProgressEntity.AyahProgressId> existingIds = existing.stream()
                .map(e -> new AyahProgressEntity.AyahProgressId(e.getPlanId(), e.getSurahRank(), e.getAyahRank()))
                .collect(Collectors.toSet());

        List<AyahProgressEntity> toDelete = existing.stream()
                .filter(e -> !newIds.contains(new AyahProgressEntity.AyahProgressId(e.getPlanId(), e.getSurahRank(), e.getAyahRank())))
                .toList();
        ayahProgressJpaRepository.deleteAll(toDelete);

        ayahProgressJpaRepository.saveAll(newProgress);

        return mapper.toDomain(entity, newProgress);
    }

    @Override
    public Optional<Plan> findById(PlanId id) {
        return jpaRepository.findById(id.id()).map(entity -> {
            List<AyahProgressEntity> progress = ayahProgressJpaRepository.findByPlanId(entity.getId());
            return mapper.toDomain(entity, progress);
        });
    }

    @Override
    public List<Plan> findAllByStudentId(StudentId studentId) {
        return jpaRepository.findAllByStudentId(studentId.value())
                .stream().map(entity -> {
                    List<AyahProgressEntity> progress = ayahProgressJpaRepository.findByPlanId(entity.getId());
                    return mapper.toDomain(entity, progress);
                }).toList();
    }
}
