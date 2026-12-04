BEGIN;
CREATE TABLE IF NOT EXISTS dam_dpm.task_calendar (
 id BIGSERIAL PRIMARY KEY, calendar_code VARCHAR(64) NOT NULL UNIQUE, name VARCHAR(128) NOT NULL,
 timezone VARCHAR(64) DEFAULT 'Asia/Shanghai', workdays TEXT, status VARCHAR(16) DEFAULT 'ACTIVE',
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS dam_dpm.task_alert (
 id BIGSERIAL PRIMARY KEY, task_instance_id BIGINT, task_name VARCHAR(128),
 severity VARCHAR(16) DEFAULT 'WARNING', status VARCHAR(16) DEFAULT 'OPEN', message VARCHAR(1024),
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, resolved_at TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_task_alert_status ON dam_dpm.task_alert(status);
COMMIT;
