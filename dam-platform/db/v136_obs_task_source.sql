BEGIN;
ALTER TABLE dam_obs.obs_task_run ADD COLUMN IF NOT EXISTS source_task_id VARCHAR(128);
CREATE UNIQUE INDEX IF NOT EXISTS uk_obs_task_source ON dam_obs.obs_task_run(source_task_id) WHERE source_task_id IS NOT NULL;
COMMIT;
