BEGIN;
CREATE SCHEMA IF NOT EXISTS dam_ai;
CREATE TABLE IF NOT EXISTS dam_ai.model_usage (
 id BIGSERIAL PRIMARY KEY, agent_type VARCHAR(64), model VARCHAR(128),
 prompt_tokens INT DEFAULT 0, completion_tokens INT DEFAULT 0, total_tokens INT DEFAULT 0,
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_model_usage_created ON dam_ai.model_usage(created_at);
COMMIT;
