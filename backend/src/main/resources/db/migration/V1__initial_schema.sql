CREATE TABLE surahs (
    id UUID PRIMARY KEY,
    rank INTEGER NOT NULL,
    name VARCHAR(255) NOT NULL,
    ayah_count INTEGER NOT NULL,

    CONSTRAINT uk_surahs_rank UNIQUE (rank),
    CONSTRAINT ck_surahs_rank CHECK (rank BETWEEN 1 AND 114),
    CONSTRAINT ck_surahs_ayah_count CHECK (ayah_count >= 1)
);

CREATE TABLE ayahs (
    id UUID PRIMARY KEY,
    surah_id UUID NOT NULL,
    content TEXT NOT NULL,
    rank_in_surah INTEGER NOT NULL,
    page_number INTEGER NOT NULL,

    CONSTRAINT fk_ayahs_surah
        FOREIGN KEY (surah_id) REFERENCES surahs (id),
    CONSTRAINT uk_ayahs_surah_rank UNIQUE (surah_id, rank_in_surah),
    CONSTRAINT ck_ayahs_content_not_empty CHECK (char_length(content) > 0),
    CONSTRAINT ck_ayahs_rank_in_surah CHECK (rank_in_surah >= 1),
    CONSTRAINT ck_ayahs_page_number CHECK (page_number BETWEEN 0 AND 604)
);

CREATE TABLE reciters (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    display_name VARCHAR(255) NOT NULL
);

CREATE TABLE cdn_reciter_mappings (
    id UUID PRIMARY KEY,
    provider_code VARCHAR(255) NOT NULL,
    internal_reciter_id UUID NOT NULL,
    external_reciter_id VARCHAR(255) NOT NULL,
    bitrate INTEGER NOT NULL,

    CONSTRAINT fk_cdn_reciter_mappings_reciter
        FOREIGN KEY (internal_reciter_id) REFERENCES reciters (id),
    CONSTRAINT uk_cdn_reciter_mappings_provider_reciter
        UNIQUE (provider_code, internal_reciter_id),
    CONSTRAINT uk_cdn_reciter_mappings_provider_external
        UNIQUE (provider_code, external_reciter_id),
    CONSTRAINT ck_cdn_reciter_mappings_bitrate
        CHECK (bitrate > 0)
);

CREATE INDEX idx_ayahs_surah_id
    ON ayahs (surah_id);
