BEGIN;
ALTER TABLE dam_dam.metadata_datasource ADD COLUMN IF NOT EXISTS data_layer VARCHAR(32);
COMMIT;
