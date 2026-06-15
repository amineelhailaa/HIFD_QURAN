package com.quranhifd.backend.quran.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.UUID;

@Entity
@Table(
        name = "cdn_reciter_mappings",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_cdn_reciter_mappings_provider_reciter",
                        columnNames = {"provider_code", "internal_reciter_id"}
                ),
                @UniqueConstraint(
                        name = "uk_cdn_reciter_mappings_provider_external",
                        columnNames = {"provider_code", "external_reciter_id"}
                )
        }
)
public class CdnReciterMappingEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(name = "provider_code", nullable = false)
    private String providerCode;

    @Column(name = "internal_reciter_id", nullable = false)
    private UUID internalReciterId;

    @Column(name = "external_reciter_id", nullable = false)
    private String externalReciterId;

    @Column(nullable = false)
    private int bitrate;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getProviderCode() { return providerCode; }
    public void setProviderCode(String providerCode) { this.providerCode = providerCode; }

    public UUID getInternalReciterId() { return internalReciterId; }
    public void setInternalReciterId(UUID internalReciterId) { this.internalReciterId = internalReciterId; }

    public String getExternalReciterId() { return externalReciterId; }
    public void setExternalReciterId(String externalReciterId) { this.externalReciterId = externalReciterId; }

    public int getBitrate() { return bitrate; }
    public void setBitrate(int bitrate) { this.bitrate = bitrate; }
}
