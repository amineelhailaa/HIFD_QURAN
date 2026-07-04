package com.quranhifd.backend.memorization.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "memorization_plans")
public class PlanEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(name = "student_id", nullable = false)
    private UUID studentId;

    @Column(name = "reciter_id", nullable = false)
    private UUID reciterId;

    @Column(nullable = false)
    private String direction;

    @Column(nullable = false)
    private String status;

    @Column(name = "ayahs_per_block", nullable = false)
    private int ayahsPerBlock;

    @Column(name = "blocks_per_session", nullable = false)
    private int blocksPerSession;

    @Column(name = "current_surah_rank")
    private Integer currentSurahRank;

    @Column(name = "current_ayah_rank")
    private Integer currentAyahRank;

    @Column(name = "ayah_states_version", nullable = false)
    private long ayahStatesVersion;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }
    public UUID getReciterId() { return reciterId; }
    public void setReciterId(UUID reciterId) { this.reciterId = reciterId; }
    public String getDirection() { return direction; }
    public void setDirection(String direction) { this.direction = direction; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getAyahsPerBlock() { return ayahsPerBlock; }
    public void setAyahsPerBlock(int ayahsPerBlock) { this.ayahsPerBlock = ayahsPerBlock; }
    public int getBlocksPerSession() { return blocksPerSession; }
    public void setBlocksPerSession(int blocksPerSession) { this.blocksPerSession = blocksPerSession; }
    public Integer getCurrentSurahRank() { return currentSurahRank; }
    public void setCurrentSurahRank(Integer currentSurahRank) { this.currentSurahRank = currentSurahRank; }
    public Integer getCurrentAyahRank() { return currentAyahRank; }
    public void setCurrentAyahRank(Integer currentAyahRank) { this.currentAyahRank = currentAyahRank; }
    public long getAyahStatesVersion() { return ayahStatesVersion; }
    public void setAyahStatesVersion(long ayahStatesVersion) { this.ayahStatesVersion = ayahStatesVersion; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
