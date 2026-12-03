SET @v11_statement = IF(
    EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'jts_job_tmplt'
          AND COLUMN_NAME = 'JOB_TYPE'
    ),
    'SET @v11_noop = 1',
    'ALTER TABLE jts_job_tmplt ADD COLUMN JOB_TYPE VARCHAR(10) NOT NULL DEFAULT ''PERIOD'' AFTER JOB_NM'
);
PREPARE v11_prepared_statement FROM @v11_statement;
EXECUTE v11_prepared_statement;
DEALLOCATE PREPARE v11_prepared_statement;
