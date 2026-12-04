BEGIN;
CREATE TABLE IF NOT EXISTS dam_dgp.lineage_version (
 id BIGSERIAL PRIMARY KEY, version_name VARCHAR(128) NOT NULL, snapshot_json TEXT,
 created_by VARCHAR(128), created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS dam_dgp.lifecycle_cost (
 id BIGSERIAL PRIMARY KEY, asset_id BIGINT, asset_name VARCHAR(255), storage_cost NUMERIC(18,2) DEFAULT 0,
 compute_cost NUMERIC(18,2) DEFAULT 0, total_cost NUMERIC(18,2) DEFAULT 0, period VARCHAR(32),
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_lifecycle_cost_period ON dam_dgp.lifecycle_cost(period);
COMMIT;
