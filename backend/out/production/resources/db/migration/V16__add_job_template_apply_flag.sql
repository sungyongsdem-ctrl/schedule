SET @has_job_apply_yn := (
  SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'jts_job_tmplt'
    AND COLUMN_NAME = 'JOB_APLY_YN'
);
SET @add_job_apply_yn_sql := IF(
  @has_job_apply_yn = 0,
  'ALTER TABLE jts_job_tmplt ADD COLUMN JOB_APLY_YN VARCHAR(1) NOT NULL DEFAULT ''Y'' AFTER REP_SPCL_APLY_DT3',
  'SELECT 1'
);
PREPARE add_job_apply_yn_stmt FROM @add_job_apply_yn_sql;
EXECUTE add_job_apply_yn_stmt;
DEALLOCATE PREPARE add_job_apply_yn_stmt;

UPDATE jts_job_tmplt
SET JOB_APLY_YN = 'Y'
WHERE JOB_APLY_YN IS NULL OR JOB_APLY_YN NOT IN ('Y', 'N');
