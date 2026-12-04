BEGIN;
CREATE TABLE IF NOT EXISTS dam_dgp.quality_alert (
 id BIGSERIAL PRIMARY KEY, rule_id BIGINT, rule_name VARCHAR(128), score NUMERIC(8,2),
 severity VARCHAR(16) DEFAULT 'WARNING', status VARCHAR(16) DEFAULT 'OPEN', message TEXT,
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, resolved_at TIMESTAMP
);
CREATE TABLE IF NOT EXISTS dam_dgp.quality_issue (
 id BIGSERIAL PRIMARY KEY, alert_id BIGINT, title VARCHAR(255) NOT NULL, assignee VARCHAR(128),
 status VARCHAR(16) DEFAULT 'OPEN', ticket_id VARCHAR(128), created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 closed_at TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_quality_alert_status ON dam_dgp.quality_alert(status);
CREATE INDEX IF NOT EXISTS idx_quality_issue_status ON dam_dgp.quality_issue(status);
COMMIT;
