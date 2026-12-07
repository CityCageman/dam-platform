BEGIN;
CREATE TABLE IF NOT EXISTS dam_dpm.task_instance (
 id BIGSERIAL PRIMARY KEY, definition_id BIGINT, task_code VARCHAR(128), run_no INT,
 status VARCHAR(16) DEFAULT 'PENDING', trigger_type VARCHAR(32), started_at TIMESTAMP,
 finished_at TIMESTAMP, error_message TEXT, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 source_service VARCHAR(128), source_task_code VARCHAR(128), source_run_id VARCHAR(128),
 title VARCHAR(255), payload TEXT
);
COMMIT;
