BEGIN;
ALTER TABLE dam_sto.sto_lakehouse_table ADD COLUMN IF NOT EXISTS storage_tier VARCHAR(16) DEFAULT 'HOT';
COMMIT;
