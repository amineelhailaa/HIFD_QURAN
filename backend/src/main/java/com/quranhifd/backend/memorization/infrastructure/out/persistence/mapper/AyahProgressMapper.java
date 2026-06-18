package com.quranhifd.backend.memorization.infrastructure.out.persistence.mapper;

import com.quranhifd.backend.memorization.domain.values.AyahRef;
import com.quranhifd.backend.memorization.domain.values.ProgressStatus;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.entity.AyahProgressEntity;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class AyahProgressMapper {

    public AyahProgressEntity toEntity(UUID planId, AyahRef ref, ProgressStatus status) {
        AyahProgressEntity entity = new AyahProgressEntity();
        entity.setPlanId(planId);
        entity.setSurahRank(ref.surahRank());
        entity.setAyahRank(ref.ayahRankInSurah());
        entity.setStatus(status.name());
        return entity;
    }

    public Map.Entry<AyahRef, ProgressStatus> toDomainEntry(AyahProgressEntity entity) {
        AyahRef ref = new AyahRef(entity.getSurahRank(), entity.getAyahRank());
        ProgressStatus status = ProgressStatus.valueOf(entity.getStatus());
        return Map.entry(ref, status);
    }
}
