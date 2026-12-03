SET @has_job_detail := (
  SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'jts_job_tmplt'
    AND COLUMN_NAME = 'JOB_DTL'
);
SET @add_job_detail_sql := IF(
  @has_job_detail = 0,
  'ALTER TABLE jts_job_tmplt ADD COLUMN JOB_DTL VARCHAR(1000) NULL AFTER JOB_NM',
  'SELECT 1'
);
PREPARE add_job_detail_stmt FROM @add_job_detail_sql;
EXECUTE add_job_detail_stmt;
DEALLOCATE PREPARE add_job_detail_stmt;

SET @has_job_location := (
  SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'jts_job_tmplt'
    AND COLUMN_NAME = 'JOB_LOC'
);
SET @add_job_location_sql := IF(
  @has_job_location = 0,
  'ALTER TABLE jts_job_tmplt ADD COLUMN JOB_LOC VARCHAR(500) NULL AFTER JOB_DTL',
  'SELECT 1'
);
PREPARE add_job_location_stmt FROM @add_job_location_sql;
EXECUTE add_job_location_stmt;
DEALLOCATE PREPARE add_job_location_stmt;
