BEGIN;
CREATE TABLE IF NOT EXISTS dam_dan.metric_version (
 id BIGSERIAL PRIMARY KEY, metric_id BIGINT NOT NULL, version INT NOT NULL,
 definition_json TEXT, status VARCHAR(16) DEFAULT 'DRAFT',
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, approved_at TIMESTAMP
);
CREATE TABLE IF NOT EXISTS dam_dan.metric_approval (
 id BIGSERIAL PRIMARY KEY, metric_id BIGINT NOT NULL, version_id BIGINT,
 status VARCHAR(16) DEFAULT 'PENDING', comment VARCHAR(512),
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, decided_at TIMESTAMP
);
CREATE TABLE IF NOT EXISTS dam_dan.metric_lineage (
 id BIGSERIAL PRIMARY KEY, metric_id BIGINT NOT NULL, source_type VARCHAR(32) NOT NULL,
 source_id BIGINT, source_name VARCHAR(255), created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_metric_version ON dam_dan.metric_version(metric_id, version);
CREATE INDEX IF NOT EXISTS idx_metric_approval_status ON dam_dan.metric_approval(status);
COMMIT;
