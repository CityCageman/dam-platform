BEGIN;
CREATE TABLE IF NOT EXISTS dam_dsp.data_api_version (
 id BIGSERIAL PRIMARY KEY, api_id BIGINT NOT NULL, version INT NOT NULL,
 spec_json TEXT, status VARCHAR(16) DEFAULT 'DRAFT', created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 published_at TIMESTAMP
);
CREATE TABLE IF NOT EXISTS dam_dsp.data_api_quota (
 id BIGSERIAL PRIMARY KEY, api_id BIGINT NOT NULL UNIQUE, daily_limit BIGINT DEFAULT 0,
 monthly_limit BIGINT DEFAULT 0, used_today BIGINT DEFAULT 0, used_month BIGINT DEFAULT 0,
 status VARCHAR(16) DEFAULT 'ACTIVE', updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_api_version ON dam_dsp.data_api_version(api_id, version);
COMMIT;
