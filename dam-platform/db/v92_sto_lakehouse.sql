BEGIN;
CREATE TABLE IF NOT EXISTS dam_sto.sto_lakehouse_table (
 id BIGSERIAL PRIMARY KEY, table_name VARCHAR(128) NOT NULL, location VARCHAR(512),
 file_format VARCHAR(32) DEFAULT 'PARQUET', partition_columns VARCHAR(512),
 small_file_count INT DEFAULT 0, storage_tier VARCHAR(16) DEFAULT 'HOT',
 status VARCHAR(16) DEFAULT 'ACTIVE', created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
COMMIT;
