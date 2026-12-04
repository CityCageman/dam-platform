BEGIN;
CREATE TABLE IF NOT EXISTS dam_obs.obs_log_offset (
 service_name VARCHAR(128) NOT NULL, file_path VARCHAR(1024) NOT NULL, offset_value BIGINT DEFAULT 0,
 updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, PRIMARY KEY(service_name,file_path)
);
COMMIT;
