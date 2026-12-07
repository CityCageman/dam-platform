BEGIN;
CREATE TABLE IF NOT EXISTS dam_dsp.data_api_rate_hit (
 id BIGSERIAL PRIMARY KEY, bucket_key VARCHAR(300) NOT NULL, hit_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_api_rate_hit_bucket ON dam_dsp.data_api_rate_hit(bucket_key, hit_at);
COMMIT;
