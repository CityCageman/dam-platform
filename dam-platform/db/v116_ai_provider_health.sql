BEGIN;
ALTER TABLE dam_ai.model_provider ADD COLUMN IF NOT EXISTS health_status VARCHAR(16);
UPDATE dam_ai.model_provider SET health_status=status WHERE status IN ('UP','DOWN');
UPDATE dam_ai.model_provider SET status='ACTIVE' WHERE status IN ('UP','DOWN');
COMMIT;
