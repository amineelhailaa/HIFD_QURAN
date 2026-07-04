package com.quranhifd.backend.memorization.infrastructure.out.persistence.adapter;

import com.quranhifd.backend.memorization.domain.repository.StreakActivityLogRepository;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.entity.StreakActivityLogEntity;
import com.quranhifd.backend.memorization.infrastructure.out.persistence.jpa.StreakActivityLogJpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public class StreakActivityLogJpaRepositoryAdapter implements StreakActivityLogRepository {

    private final StreakActivityLogJpaRepository jpaRepository;

    public StreakActivityLogJpaRepositoryAdapter(StreakActivityLogJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void recordActivity(StudentId studentId, LocalDate date) {
        if (!jpaRepository.existsById(new StreakActivityLogEntity.StreakActivityId(studentId.value(), date))) {
            jpaRepository.save(new StreakActivityLogEntity(studentId.value(), date));
        }
    }

    @Override
    public List<LocalDate> findActivityDates(StudentId studentId, LocalDate from, LocalDate to) {
        return jpaRepository.findActivityDates(studentId.value(), from, to);
    }
}
