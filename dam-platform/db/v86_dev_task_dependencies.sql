BEGIN;
CREATE TABLE IF NOT EXISTS dam_dpp.dev_task_dependency (
 id BIGSERIAL PRIMARY KEY, task_id BIGINT NOT NULL, depends_on_task_id BIGINT NOT NULL,
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, UNIQUE(task_id,depends_on_task_id)
);
COMMIT;
