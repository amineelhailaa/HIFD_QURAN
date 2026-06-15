package com.quranhifd.backend.quran.infrastructure.out.persistence.mapper;

import com.quranhifd.backend.quran.domain.model.Reciter;
import com.quranhifd.backend.quran.domain.values.ReciterId;
import com.quranhifd.backend.quran.infrastructure.out.persistence.entity.ReciterEntity;
import org.springframework.stereotype.Component;

@Component
public class ReciterMapper {

    public Reciter toDomain(ReciterEntity entity) {
        return new Reciter(
            new ReciterId(entity.getId()),
            entity.getName(),
            entity.getDisplayName()
        );
    }

    public ReciterEntity toEntity(Reciter reciter) {
        ReciterEntity entity = new ReciterEntity();
        entity.setId(reciter.getReciterId().reciterId());
        entity.setName(reciter.getReciterName());
        entity.setDisplayName(reciter.getReciterDisplayName());
        return entity;
    }
}
