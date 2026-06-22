package com.quranhifd.backend.memorization.infrastructure.out.persistence.jpa;

import com.quranhifd.backend.memorization.infrastructure.out.persistence.entity.StreakActivityLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface StreakActivityLogJpaRepository extends JpaRepository<StreakActivityLogEntity, StreakActivityLogEntity.StreakActivityId> {
    
    @Query("""
           select s.activityDate from StreakActivityLogEntity s
           where s.studentId = :studentId
           and s.activityDate >= :from
           and s.activityDate <= :to
           order by s.activityDate asc
           """)
    List<LocalDate> findActivityDates(
            @Param("studentId") UUID studentId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );
}
