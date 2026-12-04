BEGIN;
CREATE TABLE IF NOT EXISTS dam_dgp.standard_version (
 id BIGSERIAL PRIMARY KEY, standard_id BIGINT NOT NULL, version INT NOT NULL,
 snapshot_json TEXT, status VARCHAR(16) DEFAULT 'DRAFT',
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, published_at TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_standard_version ON dam_dgp.standard_version(standard_id, version);
COMMIT;
