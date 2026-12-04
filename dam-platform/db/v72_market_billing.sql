BEGIN;
CREATE TABLE IF NOT EXISTS dam_mkt.mkt_bill (
 id BIGSERIAL PRIMARY KEY, product_id BIGINT NOT NULL, subscription_id BIGINT,
 period VARCHAR(32) NOT NULL, usage_count BIGINT DEFAULT 0, amount NUMERIC(18,2) DEFAULT 0,
 status VARCHAR(16) DEFAULT 'PENDING', created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_mkt_bill_period ON dam_mkt.mkt_bill(period);
COMMIT;
