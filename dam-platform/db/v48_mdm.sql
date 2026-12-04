BEGIN;
CREATE SCHEMA IF NOT EXISTS dam_mdm;
CREATE TABLE IF NOT EXISTS dam_mdm.mdm_domain (
 id BIGSERIAL PRIMARY KEY, code VARCHAR(64) NOT NULL UNIQUE, name VARCHAR(128) NOT NULL,
 description VARCHAR(512), status VARCHAR(16) DEFAULT 'ACTIVE', created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS dam_mdm.mdm_entity (
 id BIGSERIAL PRIMARY KEY, domain_id BIGINT NOT NULL, code VARCHAR(64) NOT NULL, name VARCHAR(128) NOT NULL,
 table_name VARCHAR(128), description VARCHAR(512), status VARCHAR(16) DEFAULT 'ACTIVE',
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_mdm_entity_domain_code ON dam_mdm.mdm_entity(domain_id, code);
CREATE TABLE IF NOT EXISTS dam_mdm.mdm_source (
 id BIGSERIAL PRIMARY KEY, entity_id BIGINT NOT NULL, source_system VARCHAR(128) NOT NULL,
 source_table VARCHAR(128), match_keys VARCHAR(512), status VARCHAR(16) DEFAULT 'ACTIVE',
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS dam_mdm.mdm_match_rule (
 id BIGSERIAL PRIMARY KEY, entity_id BIGINT NOT NULL, name VARCHAR(128) NOT NULL,
 rule_json TEXT, status VARCHAR(16) DEFAULT 'ACTIVE', created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS dam_mdm.mdm_golden_record (
 id BIGSERIAL PRIMARY KEY, entity_id BIGINT NOT NULL, business_key VARCHAR(255) NOT NULL,
 data_json TEXT, version INT DEFAULT 1, status VARCHAR(16) DEFAULT 'ACTIVE',
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_mdm_gr_entity_key ON dam_mdm.mdm_golden_record(entity_id, business_key);
CREATE TABLE IF NOT EXISTS dam_mdm.mdm_distribution (
 id BIGSERIAL PRIMARY KEY, golden_record_id BIGINT NOT NULL, target_system VARCHAR(128) NOT NULL,
 status VARCHAR(16) DEFAULT 'PENDING', created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS dam_mdm.mdm_version (
 id BIGSERIAL PRIMARY KEY, entity_id BIGINT, golden_record_id BIGINT, version INT,
 snapshot_json TEXT, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_mdm_entity_domain ON dam_mdm.mdm_entity(domain_id);
CREATE INDEX IF NOT EXISTS idx_mdm_gr_entity ON dam_mdm.mdm_golden_record(entity_id);
COMMIT;
