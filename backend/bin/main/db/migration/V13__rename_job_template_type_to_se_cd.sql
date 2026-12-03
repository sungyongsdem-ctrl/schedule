SET @v13_has_job_type := (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'jts_job_tmplt'
      AND COLUMN_NAME = 'JOB_TYPE'
);
SET @v13_has_job_se_cd := (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'jts_job_tmplt'
      AND COLUMN_NAME = 'JOB_SE_CD'
);

SET @v13_update_legacy_values = IF(
    @v13_has_job_type > 0,
    'UPDATE jts_job_tmplt SET JOB_TYPE = CASE JOB_TYPE WHEN ''DAILY'' THEN ''DS'' WHEN ''PERIOD'' THEN ''PS'' WHEN ''RECURRING'' THEN ''RS'' WHEN ''SPECIAL'' THEN ''SS'' ELSE JOB_TYPE END',
    'SELECT 1'
);
PREPARE v13_update_statement FROM @v13_update_legacy_values;
EXECUTE v13_update_statement;
DEALLOCATE PREPARE v13_update_statement;

SET @v13_copy_column = IF(
    @v13_has_job_type > 0 AND @v13_has_job_se_cd > 0,
    'UPDATE jts_job_tmplt SET JOB_SE_CD = JOB_TYPE',
    'SELECT 1'
);
PREPARE v13_copy_statement FROM @v13_copy_column;
EXECUTE v13_copy_statement;
DEALLOCATE PREPARE v13_copy_statement;

SET @v13_rename_statement = IF(
    @v13_has_job_type > 0 AND @v13_has_job_se_cd = 0,
    'ALTER TABLE jts_job_tmplt CHANGE COLUMN JOB_TYPE JOB_SE_CD VARCHAR(3) NOT NULL DEFAULT ''PS''',
    IF(
        @v13_has_job_type = 0 AND @v13_has_job_se_cd = 0,
        'ALTER TABLE jts_job_tmplt ADD COLUMN JOB_SE_CD VARCHAR(3) NOT NULL DEFAULT ''PS'' AFTER JOB_NM',
        IF(
            @v13_has_job_type > 0 AND @v13_has_job_se_cd > 0,
            'ALTER TABLE jts_job_tmplt DROP COLUMN JOB_TYPE',
            'SELECT 1'
        )
    )
);
PREPARE v13_rename_prepared_statement FROM @v13_rename_statement;
EXECUTE v13_rename_prepared_statement;
DEALLOCATE PREPARE v13_rename_prepared_statement;
