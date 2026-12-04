BEGIN;
CREATE SCHEMA IF NOT EXISTS dam_dap;
CREATE TABLE IF NOT EXISTS dam_dap.integration_job (
 id BIGSERIAL PRIMARY KEY, job_code VARCHAR(64) NOT NULL UNIQUE, job_name VARCHAR(128) NOT NULL,
 source_type VARCHAR(32) NOT NULL, source_config JSONB, target_type VARCHAR(32) NOT NULL,
 target_config JSONB, sync_mode VARCHAR(32), status VARCHAR(16) NOT NULL DEFAULT 'DRAFT',
 last_run_at TIMESTAMP, last_error TEXT, created_at TIMESTAMP NOT NULL DEFAULT now(),
 created_by VARCHAR(64), updated_at TIMESTAMP NOT NULL DEFAULT now(), updated_by VARCHAR(64),
 deleted_at TIMESTAMP
);
CREATE TABLE IF NOT EXISTS dam_dap.integration_run (
 id BIGSERIAL PRIMARY KEY, job_id BIGINT NOT NULL, run_no INT NOT NULL,
 status VARCHAR(16) NOT NULL DEFAULT 'PENDING', rows_read BIGINT DEFAULT 0, rows_written BIGINT DEFAULT 0,
 started_at TIMESTAMP, finished_at TIMESTAMP, error_message TEXT, created_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_integration_job_status ON dam_dap.integration_job(status);
CREATE INDEX IF NOT EXISTS idx_integration_run_job ON dam_dap.integration_run(job_id);
COMMIT;
