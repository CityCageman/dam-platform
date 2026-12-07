BEGIN;
ALTER TABLE dam_dpm.sys_notification ADD COLUMN IF NOT EXISTS tenant_id BIGINT;
CREATE INDEX IF NOT EXISTS idx_notification_tenant ON dam_dpm.sys_notification(tenant_id);
COMMIT;
