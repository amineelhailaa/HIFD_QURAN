CREATE TABLE user_profiles (
    user_id UUID PRIMARY KEY,
    display_name VARCHAR(255) NOT NULL,
    preferred_reciter_id UUID,
    language VARCHAR(10) NOT NULL DEFAULT 'en',
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_user_profiles_reciter
        FOREIGN KEY (preferred_reciter_id) REFERENCES reciters (id)
);
