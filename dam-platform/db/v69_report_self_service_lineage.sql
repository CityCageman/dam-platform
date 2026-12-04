BEGIN;
CREATE TABLE IF NOT EXISTS dam_dan.report_lineage (
 id BIGSERIAL PRIMARY KEY, report_id BIGINT NOT NULL, source_type VARCHAR(32) NOT NULL,
 source_id BIGINT, source_name VARCHAR(255), created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_report_lineage_report ON dam_dan.report_lineage(report_id);
COMMIT;
