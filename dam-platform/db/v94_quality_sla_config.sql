BEGIN;
CREATE TABLE IF NOT EXISTS dam_dgp.quality_sla_config (
 severity VARCHAR(32) PRIMARY KEY, days INT NOT NULL DEFAULT 3, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
INSERT INTO dam_dgp.quality_sla_config(severity,days) VALUES
('ERROR',1),('HIGH',2),('WARNING',3),('INFO',7)
ON CONFLICT (severity) DO NOTHING;
COMMIT;
