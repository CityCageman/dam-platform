BEGIN;
CREATE TABLE IF NOT EXISTS dam_dgp.metadata_quality_rule (
 id BIGSERIAL PRIMARY KEY, rule_code VARCHAR(64) NOT NULL UNIQUE, rule_type VARCHAR(64) NOT NULL,
 rule_level VARCHAR(32), target_table_id BIGINT, target_column VARCHAR(128), rule_expression TEXT,
 expect_value VARCHAR(200), severity VARCHAR(32), is_scheduled BOOLEAN DEFAULT FALSE,
 cron_expression VARCHAR(100), description VARCHAR(500), department VARCHAR(128), status INT DEFAULT 1,
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, created_by VARCHAR(128),
 updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, updated_by VARCHAR(128), deleted_at TIMESTAMP
);
COMMIT;
