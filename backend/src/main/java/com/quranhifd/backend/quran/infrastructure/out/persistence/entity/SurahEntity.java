package com.quranhifd.backend.quran.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "surahs")
public class SurahEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(nullable = false, unique = true)
    private int rank;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int ayahCount;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAyahCount() { return ayahCount; }
    public void setAyahCount(int ayahCount) { this.ayahCount = ayahCount; }
}
