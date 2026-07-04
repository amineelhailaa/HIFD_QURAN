package com.quranhifd.backend.memorization.infrastructure.out.persistence.mapper;

import com.quranhifd.backend.memorization.domain.model.Streak;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.entity.StreakEntity;
import org.springframework.stereotype.Component;

@Component
public class StreakMapper {

    public StreakEntity toEntity(Streak streak) {
        StreakEntity entity = new StreakEntity();
        entity.setStudentId(streak.getStudentId().value());
        entity.setCurrentStreak(streak.getCurrentStreak());
        entity.setLongestStreak(streak.getLongestStreak());
        entity.setLastActiveDate(streak.getLastActiveDate());
        return entity;
    }

    public Streak toDomain(StreakEntity entity) {
        return Streak.reconstitute(
                new StudentId(entity.getStudentId()),
                entity.getCurrentStreak(),
                entity.getLongestStreak(),
                entity.getLastActiveDate()
        );
    }
}
