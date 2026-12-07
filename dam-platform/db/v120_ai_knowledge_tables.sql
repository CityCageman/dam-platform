BEGIN;
CREATE TABLE IF NOT EXISTS dam_ai.knowledge_category (
 id BIGSERIAL PRIMARY KEY, category_code VARCHAR(64), category_name VARCHAR(128), parent_id BIGINT,
 category_path VARCHAR(512), category_level INT, description VARCHAR(1024), sort_order INT DEFAULT 0,
 status INT DEFAULT 1, external_tag_id VARCHAR(128), external_tag_name VARCHAR(128), external_tag_color VARCHAR(32),
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, created_by VARCHAR(128), updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 updated_by VARCHAR(128), deleted_at TIMESTAMP
);
CREATE TABLE IF NOT EXISTS dam_ai.knowledge_entry (
 id BIGSERIAL PRIMARY KEY, category_id BIGINT, title VARCHAR(255), metric_id BIGINT, content TEXT,
 source_type VARCHAR(32), source_id VARCHAR(128), source_key VARCHAR(255),
 tags JSONB DEFAULT '[]'::jsonb, vector_id VARCHAR(200), external_kb_id VARCHAR(200),
 entry_type VARCHAR(32), definition TEXT, usage_note TEXT, aliases JSONB DEFAULT '[]'::jsonb,
 field_mappings JSONB DEFAULT '[]'::jsonb, related_metrics JSONB DEFAULT '[]'::jsonb, sql_example TEXT,
 report_spec JSONB DEFAULT '{}'::jsonb, source_system VARCHAR(128), owner VARCHAR(128),
 publish_status VARCHAR(32) DEFAULT 'DRAFT', version INT DEFAULT 1, effective_from TIMESTAMP, effective_to TIMESTAMP,
 external_doc_id VARCHAR(200), external_summary TEXT, external_metadata JSONB DEFAULT '{}'::jsonb,
 external_tags JSONB DEFAULT '[]'::jsonb, external_parse_status VARCHAR(32), external_updated_at TIMESTAMP,
 sync_status VARCHAR(32) DEFAULT 'LOCAL_ONLY', last_synced_at TIMESTAMP, last_error VARCHAR(1024),
 embedding_status VARCHAR(32) DEFAULT 'PENDING', enabled INT DEFAULT 1,
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, created_by VARCHAR(128), updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 updated_by VARCHAR(128), deleted_at TIMESTAMP
);
CREATE TABLE IF NOT EXISTS dam_ai.knowledge_sync_config (
 id BIGSERIAL PRIMARY KEY, external_kb_id VARCHAR(200), external_kb_name VARCHAR(255),
 auto_sync INT DEFAULT 0, status INT DEFAULT 1, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 created_by VARCHAR(128), updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, updated_by VARCHAR(128)
);
COMMIT;
