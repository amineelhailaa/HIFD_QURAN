package com.quranhifd.backend.quran.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "ayahs")
public class AyahEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(nullable = false)
    private UUID surahId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false)
    private int rankInSurah;

    @Column(nullable = false)
    private int pageNumber;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getSurahId() { return surahId; }
    public void setSurahId(UUID surahId) { this.surahId = surahId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public int getRankInSurah() { return rankInSurah; }
    public void setRankInSurah(int rankInSurah) { this.rankInSurah = rankInSurah; }

    public int getPageNumber() { return pageNumber; }
    public void setPageNumber(int pageNumber) { this.pageNumber = pageNumber; }
}
