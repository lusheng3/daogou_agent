-- Foundation baseline migration: system metadata registry (no business tables yet)
CREATE TABLE IF NOT EXISTS system_metadata (
    meta_key VARCHAR(64) NOT NULL PRIMARY KEY,
    meta_value VARCHAR(255) NOT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO system_metadata (meta_key, meta_value)
VALUES ('schema_baseline', 'platform-foundation-v1');
