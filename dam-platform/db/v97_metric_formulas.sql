BEGIN;
CREATE TABLE IF NOT EXISTS dam_dan.metric_formula (
 id BIGSERIAL PRIMARY KEY, metric_code VARCHAR(128) NOT NULL, name VARCHAR(128),
 expression TEXT NOT NULL, variables_json TEXT, status VARCHAR(16) DEFAULT 'ACTIVE',
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_metric_formula_code ON dam_dan.metric_formula(metric_code);
COMMIT;
