BEGIN;
ALTER TABLE dam_dan.report_catalog ADD COLUMN IF NOT EXISTS drill_sql TEXT;
ALTER TABLE dam_dan.report_catalog ADD COLUMN IF NOT EXISTS department VARCHAR(128);
COMMIT;
