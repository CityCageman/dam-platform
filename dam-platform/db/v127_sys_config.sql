BEGIN;
CREATE TABLE IF NOT EXISTS dam_dpm.sys_config (
 id BIGSERIAL PRIMARY KEY, config_type VARCHAR(32) NOT NULL DEFAULT 'SYSTEM',
 config_code VARCHAR(200) NOT NULL, config_name VARCHAR(255), config_value TEXT,
 description VARCHAR(512), sort_order INT DEFAULT 0, status INT DEFAULT 1,
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, created_by VARCHAR(128),
 updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, updated_by VARCHAR(128), deleted_at TIMESTAMP
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_sys_config_code ON dam_dpm.sys_config(config_code);
COMMIT;
