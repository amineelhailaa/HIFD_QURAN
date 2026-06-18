package com.quranhifd.backend.memorization.infrastructure.out.persistence.mapper;

import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.values.AyahRef;
import com.quranhifd.backend.memorization.domain.values.AyahsPerBlock;
import com.quranhifd.backend.memorization.domain.values.BlocksPerSession;
import com.quranhifd.backend.memorization.domain.values.Direction;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.PlanStatus;
import com.quranhifd.backend.memorization.domain.values.ProgressStatus;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.entity.AyahProgressEntity;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.entity.PlanEntity;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.jpa.AyahProgressJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class PlanMapper {

    private final AyahProgressMapper ayahProgressMapper;
    private final AyahProgressJpaRepository ayahProgressJpaRepository;

    public PlanMapper(AyahProgressMapper ayahProgressMapper, AyahProgressJpaRepository ayahProgressJpaRepository) {
        this.ayahProgressMapper = ayahProgressMapper;
        this.ayahProgressJpaRepository = ayahProgressJpaRepository;
    }

    public Plan toDomain(PlanEntity entity) {
        List<AyahProgressEntity> progressEntities = ayahProgressJpaRepository.findByPlanId(entity.getId());
        Map<AyahRef, ProgressStatus> ayahStates = progressEntities.stream()
                .map(ayahProgressMapper::toDomainEntry)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        AyahRef currentPosition = null;
        if (entity.getCurrentSurahRank() != null && entity.getCurrentAyahRank() != null) {
            currentPosition = new AyahRef(entity.getCurrentSurahRank(), entity.getCurrentAyahRank());
        }

        return Plan.reconstitute(
                new PlanId(entity.getId()),
                new StudentId(entity.getStudentId()),
                Direction.valueOf(entity.getDirection()),
                new AyahsPerBlock(entity.getAyahsPerBlock()),
                new BlocksPerSession(entity.getBlocksPerSession()),
                currentPosition,
                PlanStatus.valueOf(entity.getStatus()),
                ayahStates,
                entity.getAyahStatesVersion(),
                entity.getCreatedAt()
        );
    }

    public PlanEntity toEntity(Plan plan) {
        PlanEntity entity = new PlanEntity();
        entity.setId(plan.getId().id());
        entity.setStudentId(plan.getStudentId().value());
        entity.setDirection(plan.getDirection().name());
        entity.setStatus(plan.getStatus().name());
        entity.setAyahsPerBlock(plan.getAyahsPerBlock().value());
        entity.setBlocksPerSession(plan.getBlocksPerSession().value());
        if (plan.getCurrentPosition() == null) {
            entity.setCurrentSurahRank(null);
            entity.setCurrentAyahRank(null);
        } else {
            entity.setCurrentSurahRank(plan.getCurrentPosition().surahRank());
            entity.setCurrentAyahRank(plan.getCurrentPosition().ayahRankInSurah());
        }
        entity.setAyahStatesVersion(plan.getAyahStatesVersion());
        entity.setCreatedAt(plan.getCreatedAt());
        return entity;
    }

    public List<AyahProgressEntity> toProgressEntities(Plan plan) {
        return plan.getAyahStates().entrySet().stream()
                .map(e -> ayahProgressMapper.toEntity(plan.getId().id(), e.getKey(), e.getValue()))
                .toList();
    }
}
