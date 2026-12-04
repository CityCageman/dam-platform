BEGIN;
CREATE TABLE IF NOT EXISTS dam_dan.report_subscription (
 id BIGSERIAL PRIMARY KEY, report_id BIGINT NOT NULL, subscriber VARCHAR(128) NOT NULL,
 frequency VARCHAR(32) DEFAULT 'DAILY', channel VARCHAR(32) DEFAULT 'EMAIL',
 status VARCHAR(16) DEFAULT 'ACTIVE', created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 last_sent_at TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_report_sub_report ON dam_dan.report_subscription(report_id);
COMMIT;
