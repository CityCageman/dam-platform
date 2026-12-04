BEGIN;
CREATE TABLE IF NOT EXISTS dam_dsp.data_api_key (
 id BIGSERIAL PRIMARY KEY, key_prefix VARCHAR(16) NOT NULL, key_hash VARCHAR(128) NOT NULL UNIQUE,
 subscriber VARCHAR(128), name VARCHAR(128), status VARCHAR(16) DEFAULT 'ACTIVE',
 expires_at TIMESTAMP, last_used_at TIMESTAMP, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 created_by VARCHAR(128)
);
CREATE INDEX IF NOT EXISTS idx_data_api_key_subscriber_status ON dam_dsp.data_api_key(subscriber,status);
COMMIT;
