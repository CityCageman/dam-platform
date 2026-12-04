BEGIN;
CREATE TABLE IF NOT EXISTS dam_dgp.security_data_policy (
 id BIGSERIAL PRIMARY KEY, policy_name VARCHAR(128) NOT NULL, table_id BIGINT, table_name VARCHAR(128),
 column_name VARCHAR(128), role_code VARCHAR(64), policy_type VARCHAR(16) DEFAULT 'COLUMN',
 expression VARCHAR(1024), mask_rule VARCHAR(128), status VARCHAR(16) DEFAULT 'ACTIVE',
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_security_policy_table ON dam_dgp.security_data_policy(table_id);
COMMIT;
