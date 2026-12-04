BEGIN;
CREATE TABLE IF NOT EXISTS dam_dam.data_contract (
 id BIGSERIAL PRIMARY KEY, contract_code VARCHAR(64) NOT NULL UNIQUE, name VARCHAR(128) NOT NULL,
 asset_id BIGINT, table_name VARCHAR(128), version INT DEFAULT 1, status VARCHAR(16) DEFAULT 'DRAFT',
 schema_json TEXT, owner_name VARCHAR(128), description VARCHAR(1024),
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 published_at TIMESTAMP
);
CREATE TABLE IF NOT EXISTS dam_dam.data_contract_version (
 id BIGSERIAL PRIMARY KEY, contract_id BIGINT NOT NULL, version INT NOT NULL,
 schema_json TEXT, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_contract_asset ON dam_dam.data_contract(asset_id);
COMMIT;
