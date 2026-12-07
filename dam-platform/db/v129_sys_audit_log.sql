BEGIN;
CREATE TABLE IF NOT EXISTS dam_dpm.sys_audit_log (
 id BIGSERIAL PRIMARY KEY, trace_id VARCHAR(64), session_id VARCHAR(128), operator_id VARCHAR(128),
 operator_ip VARCHAR(64), user_agent TEXT, module VARCHAR(64), operation VARCHAR(128),
 operation_type VARCHAR(64), target_type VARCHAR(64), target_id VARCHAR(128), target_name VARCHAR(255),
 request_method VARCHAR(16), request_url TEXT, request_params JSONB, response_status INT,
 response_body TEXT, duration_ms BIGINT, is_success BOOLEAN DEFAULT TRUE, error_message TEXT,
 risk_level VARCHAR(32), operation_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 status INT DEFAULT 1, created_by VARCHAR(128), updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 updated_by VARCHAR(128), deleted_at TIMESTAMP
);
COMMIT;
