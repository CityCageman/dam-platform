BEGIN;
ALTER TABLE dam_ai.model_provider ADD COLUMN IF NOT EXISTS api_key_cipher TEXT;
COMMIT;
