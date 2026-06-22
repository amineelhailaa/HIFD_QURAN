package com.quranhifd.backend.memorization.infrastructure.out.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "streak_activity_log")
@IdClass(StreakActivityLogEntity.StreakActivityId.class)
public class StreakActivityLogEntity {

    @Id
    private UUID studentId;

    @Id
    private LocalDate activityDate;

    public StreakActivityLogEntity() {}

    public StreakActivityLogEntity(UUID studentId, LocalDate activityDate) {
        this.studentId = studentId;
        this.activityDate = activityDate;
    }

    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }

    public LocalDate getActivityDate() { return activityDate; }
    public void setActivityDate(LocalDate activityDate) { this.activityDate = activityDate; }

    public static class StreakActivityId implements java.io.Serializable {
        private UUID studentId;
        private LocalDate activityDate;

        public StreakActivityId() {}

        public StreakActivityId(UUID studentId, LocalDate activityDate) {
            this.studentId = studentId;
            this.activityDate = activityDate;
        }

        public UUID getStudentId() { return studentId; }
        public void setStudentId(UUID studentId) { this.studentId = studentId; }
        public LocalDate getActivityDate() { return activityDate; }
        public void setActivityDate(LocalDate activityDate) { this.activityDate = activityDate; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            StreakActivityId that = (StreakActivityId) o;
            return Objects.equals(studentId, that.studentId) && Objects.equals(activityDate, that.activityDate);
        }

        @Override
        public int hashCode() {
            return Objects.hash(studentId, activityDate);
        }
    }
}
