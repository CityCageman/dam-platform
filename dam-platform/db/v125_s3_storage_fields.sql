BEGIN;
ALTER TABLE dam_sto.sto_storage_resource ADD COLUMN IF NOT EXISTS access_key VARCHAR(255);
ALTER TABLE dam_sto.sto_storage_resource ADD COLUMN IF NOT EXISTS secret_key_cipher TEXT;
ALTER TABLE dam_sto.sto_storage_resource ADD COLUMN IF NOT EXISTS region VARCHAR(64);
COMMIT;
