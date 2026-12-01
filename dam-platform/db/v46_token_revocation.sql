-- v46: 多实例 JWT 退出撤销表
BEGIN;
CREATE TABLE IF NOT EXISTS dam_dpm.sys_token_revocation (
  token_hash varchar(64) PRIMARY KEY,
  expires_at timestamp NOT NULL,
  created_at timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_token_revocation_expires ON dam_dpm.sys_token_revocation(expires_at);
COMMIT;
