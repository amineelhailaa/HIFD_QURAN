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

CREATE INDEX idx_ayahs_surah_id ON ayahs (surah_id);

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
    CONSTRAINT ck_cdn_reciter_mappings_bitrate CHECK (bitrate > 0)
);

CREATE TABLE memorization_plans (
    id UUID PRIMARY KEY,
    student_id UUID NOT NULL,
    direction VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',
    ayahs_per_block INT NOT NULL CHECK (ayahs_per_block BETWEEN 1 AND 20),
    blocks_per_session INT NOT NULL CHECK (blocks_per_session BETWEEN 1 AND 10),
    current_surah_rank INT,
    current_ayah_rank INT,
    ayah_states_version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE memorization_sessions (
    id UUID PRIMARY KEY,
    plan_id UUID NOT NULL REFERENCES memorization_plans(id),
    status VARCHAR(20) NOT NULL,
    plan_ayah_states_version BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    completed_at TIMESTAMP
);

CREATE TABLE memorization_blocks (
    id UUID PRIMARY KEY,
    session_id UUID NOT NULL REFERENCES memorization_sessions(id) ON DELETE CASCADE,
    ayah_refs JSONB NOT NULL,
    phase VARCHAR(20) NOT NULL,
    block_order INT NOT NULL,
    CONSTRAINT uk_session_block_order UNIQUE (session_id, block_order)
);

CREATE TABLE memorization_ayah_progress (
    plan_id UUID NOT NULL REFERENCES memorization_plans(id) ON DELETE CASCADE,
    surah_rank INT NOT NULL,
    ayah_rank INT NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('MEMORIZED', 'SKIPPED')),
    PRIMARY KEY (plan_id, surah_rank, ayah_rank)
);

CREATE INDEX idx_sessions_plan_status ON memorization_sessions(plan_id, status);
CREATE INDEX idx_blocks_session ON memorization_blocks(session_id);
CREATE INDEX idx_ayah_progress_plan ON memorization_ayah_progress(plan_id);
