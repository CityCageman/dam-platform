BEGIN;
CREATE TABLE IF NOT EXISTS dam_dpm.schedule_backfill (
 id BIGSERIAL PRIMARY KEY, job_id BIGINT NOT NULL, start_date DATE NOT NULL, end_date DATE NOT NULL,
 status VARCHAR(16) DEFAULT 'PENDING', created_by VARCHAR(128), created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 finished_at TIMESTAMP
);
CREATE TABLE IF NOT EXISTS dam_dpm.schedule_calendar (
 id BIGSERIAL PRIMARY KEY, calendar_code VARCHAR(64) NOT NULL UNIQUE, name VARCHAR(128) NOT NULL,
 timezone VARCHAR(64) DEFAULT 'Asia/Shanghai', workdays TEXT, status VARCHAR(16) DEFAULT 'ACTIVE',
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS dam_dpm.schedule_sla (
 id BIGSERIAL PRIMARY KEY, job_id BIGINT NOT NULL UNIQUE, expected_minutes INT DEFAULT 60,
 alert_channel VARCHAR(64), enabled BOOLEAN DEFAULT TRUE, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_backfill_status ON dam_dpm.schedule_backfill(status);
COMMIT;
