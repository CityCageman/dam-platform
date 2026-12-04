BEGIN;
CREATE TABLE IF NOT EXISTS dam_dap.integration_cdc_subscription (
 id BIGSERIAL PRIMARY KEY, name VARCHAR(128) NOT NULL, source_system VARCHAR(128),
 source_table VARCHAR(128), slot_name VARCHAR(128), status VARCHAR(16) DEFAULT 'ACTIVE',
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS dam_dap.integration_message (
 id BIGSERIAL PRIMARY KEY, topic VARCHAR(128) NOT NULL, message_key VARCHAR(128),
 payload TEXT, status VARCHAR(16) DEFAULT 'RECEIVED', received_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 processed_at TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_integration_message_status ON dam_dap.integration_message(status);
COMMIT;
