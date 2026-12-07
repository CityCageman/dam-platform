BEGIN;
CREATE TABLE IF NOT EXISTS dam_dgp.metadata_lifecycle_policy (
 id BIGSERIAL PRIMARY KEY, policy_code VARCHAR(64) NOT NULL UNIQUE, policy_name VARCHAR(128) NOT NULL,
 target_type VARCHAR(32), target_id BIGINT, hot_days INT, cold_days INT, archive_days INT, purge_days INT,
 cold_storage_location VARCHAR(512), archive_storage_location VARCHAR(512), archive_format VARCHAR(32),
 auto_execute BOOLEAN DEFAULT FALSE, last_execute_time TIMESTAMP, description VARCHAR(1024),
 status INT DEFAULT 1, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, created_by VARCHAR(128),
 updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, updated_by VARCHAR(128)
);
COMMIT;
