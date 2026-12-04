BEGIN;
CREATE TABLE IF NOT EXISTS dam_dgp.quality_rule_template (
 id BIGSERIAL PRIMARY KEY, name VARCHAR(128) NOT NULL, rule_type VARCHAR(32) NOT NULL,
 description VARCHAR(1024), config_json TEXT, status VARCHAR(16) DEFAULT 'ACTIVE',
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
INSERT INTO dam_dgp.quality_rule_template(name,rule_type,description,config_json,status)
SELECT '非空校验','NOT_NULL','字段值不能为空','{"expression":"column IS NOT NULL"}','ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM dam_dgp.quality_rule_template WHERE name='非空校验');
INSERT INTO dam_dgp.quality_rule_template(name,rule_type,description,config_json,status)
SELECT '数值范围','RANGE','数值必须在指定区间','{"min":0,"max":100}','ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM dam_dgp.quality_rule_template WHERE name='数值范围');
INSERT INTO dam_dgp.quality_rule_template(name,rule_type,description,config_json,status)
SELECT '唯一性','UNIQUE','字段值必须唯一','{"expression":"COUNT(*) = COUNT(DISTINCT column)"}','ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM dam_dgp.quality_rule_template WHERE name='唯一性');
COMMIT;
