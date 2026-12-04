BEGIN;
CREATE TABLE IF NOT EXISTS dam_dap.integration_checkpoint (
 id BIGSERIAL PRIMARY KEY, job_id BIGINT NOT NULL UNIQUE, source_type VARCHAR(32),
 cursor_value VARCHAR(1024), updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS dam_dap.integration_validation (
 id BIGSERIAL PRIMARY KEY, job_id BIGINT NOT NULL, run_id BIGINT,
 rule_name VARCHAR(128) NOT NULL, expected_value VARCHAR(512), actual_value VARCHAR(512),
 status VARCHAR(16) DEFAULT 'PENDING', message VARCHAR(1024), created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_integration_validation_job ON dam_dap.integration_validation(job_id);
COMMIT;
