BEGIN;
CREATE TABLE IF NOT EXISTS dam_mdm.mdm_review_queue (
 id BIGSERIAL PRIMARY KEY, entity_id BIGINT, business_key VARCHAR(128), input_json TEXT,
 candidate_id BIGINT, score NUMERIC(8,4), status VARCHAR(16) DEFAULT 'PENDING',
 reviewer VARCHAR(128), comment VARCHAR(1024), created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 decided_at TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_mdm_review_status ON dam_mdm.mdm_review_queue(status);
COMMIT;
