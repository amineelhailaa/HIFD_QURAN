package com.quranhifd.backend.quran.infrastructure.out.persistence.mapper;

import com.quranhifd.backend.quran.domain.model.Surah;
import com.quranhifd.backend.quran.domain.values.SurahAyahCount;
import com.quranhifd.backend.quran.domain.values.SurahId;
import com.quranhifd.backend.quran.domain.values.SurahRank;
import com.quranhifd.backend.quran.infrastructure.out.persistence.entity.SurahEntity;
import org.springframework.stereotype.Component;

@Component
public class SurahMapper {

    public Surah toDomain(SurahEntity entity) {
        return new Surah(
            new SurahId(entity.getId()),
            new SurahRank(entity.getRank()),
            entity.getName(),
            new SurahAyahCount(entity.getAyahCount())
        );
    }

    public SurahEntity toEntity(Surah surah) {
        SurahEntity entity = new SurahEntity();
        entity.setId(surah.getSurahId().surahId());
        entity.setRank(surah.getSurahRank().value());
        entity.setName(surah.getSurahName());
        entity.setAyahCount(surah.getSurahAyahCount().value());
        return entity;
    }
}
