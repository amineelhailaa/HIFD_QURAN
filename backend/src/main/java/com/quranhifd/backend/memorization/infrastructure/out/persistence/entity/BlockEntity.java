package com.quranhifd.backend.memorization.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "memorization_blocks")
public class BlockEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(name = "session_id", nullable = false)
    private UUID sessionId;

    @Column(name = "ayah_refs", nullable = false, columnDefinition = "JSONB")
    private String ayahRefs;

    @Column(nullable = false)
    private String phase;

    @Column(name = "block_order", nullable = false)
    private int blockOrder;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getSessionId() { return sessionId; }
    public void setSessionId(UUID sessionId) { this.sessionId = sessionId; }
    public String getAyahRefs() { return ayahRefs; }
    public void setAyahRefs(String ayahRefs) { this.ayahRefs = ayahRefs; }
    public String getPhase() { return phase; }
    public void setPhase(String phase) { this.phase = phase; }
    public int getBlockOrder() { return blockOrder; }
    public void setBlockOrder(int blockOrder) { this.blockOrder = blockOrder; }
}
