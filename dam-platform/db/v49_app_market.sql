BEGIN;
CREATE SCHEMA IF NOT EXISTS dam_mkt;
CREATE TABLE IF NOT EXISTS dam_mkt.mkt_product (
 id BIGSERIAL PRIMARY KEY, code VARCHAR(64) NOT NULL UNIQUE, name VARCHAR(128) NOT NULL,
 description VARCHAR(1024), category VARCHAR(64), owner_name VARCHAR(128), status VARCHAR(16) DEFAULT 'DRAFT',
 price NUMERIC(18,2) DEFAULT 0, billing_unit VARCHAR(32), created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 published_at TIMESTAMP
);
CREATE TABLE IF NOT EXISTS dam_mkt.mkt_subscription (
 id BIGSERIAL PRIMARY KEY, product_id BIGINT NOT NULL, subscriber VARCHAR(128) NOT NULL,
 status VARCHAR(16) DEFAULT 'PENDING', created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 approved_at TIMESTAMP, remark VARCHAR(512)
);
CREATE TABLE IF NOT EXISTS dam_mkt.mkt_metering (
 id BIGSERIAL PRIMARY KEY, product_id BIGINT NOT NULL, subscription_id BIGINT,
 usage_count BIGINT DEFAULT 0, amount NUMERIC(18,2) DEFAULT 0, period VARCHAR(32),
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS dam_mkt.mkt_rating (
 id BIGSERIAL PRIMARY KEY, product_id BIGINT NOT NULL, user_name VARCHAR(128),
 score INT DEFAULT 5, comment VARCHAR(1024), created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_mkt_product_status ON dam_mkt.mkt_product(status);
CREATE INDEX IF NOT EXISTS idx_mkt_sub_product ON dam_mkt.mkt_subscription(product_id);
COMMIT;
