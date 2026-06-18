package com.quranhifd.backend.memorization.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "memorization_ayah_progress")
@IdClass(AyahProgressEntity.AyahProgressId.class)
public class AyahProgressEntity {

    @Id
    @Column(name = "plan_id", nullable = false)
    private UUID planId;

    @Id
    @Column(name = "surah_rank", nullable = false)
    private int surahRank;

    @Id
    @Column(name = "ayah_rank", nullable = false)
    private int ayahRank;

    @Column(nullable = false)
    private String status;

    public UUID getPlanId() { return planId; }
    public void setPlanId(UUID planId) { this.planId = planId; }
    public int getSurahRank() { return surahRank; }
    public void setSurahRank(int surahRank) { this.surahRank = surahRank; }
    public int getAyahRank() { return ayahRank; }
    public void setAyahRank(int ayahRank) { this.ayahRank = ayahRank; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public static class AyahProgressId implements Serializable {
        private UUID planId;
        private int surahRank;
        private int ayahRank;

        public AyahProgressId() {}
        public AyahProgressId(UUID planId, int surahRank, int ayahRank) {
            this.planId = planId;
            this.surahRank = surahRank;
            this.ayahRank = ayahRank;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof AyahProgressId that)) return false;
            return surahRank == that.surahRank && ayahRank == that.ayahRank && Objects.equals(planId, that.planId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(planId, surahRank, ayahRank);
        }
    }
}
