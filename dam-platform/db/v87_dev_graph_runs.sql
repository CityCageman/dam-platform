BEGIN;
CREATE TABLE IF NOT EXISTS dam_dpp.dev_task_graph_run (
 id BIGSERIAL PRIMARY KEY, task_id BIGINT NOT NULL, status VARCHAR(16) DEFAULT 'RUNNING',
 result_json TEXT, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, finished_at TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_dev_graph_task ON dam_dpp.dev_task_graph_run(task_id);
COMMIT;
