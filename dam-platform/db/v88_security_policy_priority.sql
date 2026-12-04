BEGIN;
ALTER TABLE dam_dgp.security_data_policy ADD COLUMN IF NOT EXISTS priority INT DEFAULT 100;
CREATE INDEX IF NOT EXISTS idx_security_policy_priority ON dam_dgp.security_data_policy(priority);
COMMIT;
