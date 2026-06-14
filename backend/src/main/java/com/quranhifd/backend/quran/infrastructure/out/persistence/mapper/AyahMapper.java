package com.quranhifd.backend.quran.infrastructure.out.persistence.mapper;

import com.quranhifd.backend.quran.domain.model.Ayah;
import com.quranhifd.backend.quran.domain.values.*;
import com.quranhifd.backend.quran.infrastructure.out.persistence.entity.AyahEntity;
import org.springframework.stereotype.Component;

@Component
public class AyahMapper {

    public Ayah toDomain(AyahEntity entity) {
        return new Ayah(
            new AyahId(entity.getId()),
            new AyahContent(entity.getContent()),
            new SurahId(entity.getSurahId()),
            new AyahRankInSurah(entity.getRankInSurah()),
            new PageNumber(entity.getPageNumber())
        );
    }

    public AyahEntity toEntity(Ayah ayah) {
        AyahEntity entity = new AyahEntity();
        entity.setId(ayah.getAyahId().ayahId());
        entity.setSurahId(ayah.getSurahId().surahId());
        entity.setContent(ayah.getAyahContent().value());
        entity.setRankInSurah(ayah.getAyahRankInSurah().value());
        entity.setPageNumber(ayah.getPageNumber().value());
        return entity;
    }
}
