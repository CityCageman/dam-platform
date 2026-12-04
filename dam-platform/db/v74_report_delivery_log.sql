BEGIN;
CREATE TABLE IF NOT EXISTS dam_dan.report_delivery_log (
 id BIGSERIAL PRIMARY KEY, subscription_id BIGINT NOT NULL, report_id BIGINT,
 channel VARCHAR(32), status VARCHAR(16) DEFAULT 'SENT', message VARCHAR(1024),
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_report_delivery_sub ON dam_dan.report_delivery_log(subscription_id);
COMMIT;
