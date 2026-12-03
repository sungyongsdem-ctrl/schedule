SET @v18_statement = IF(
    EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'JTS_JOB'
          AND COLUMN_NAME = 'JOB_DTL'
    ),
    'SET @v18_noop = 1',
    'ALTER TABLE JTS_JOB ADD COLUMN JOB_DTL VARCHAR(1000) NULL AFTER JOB_NM'
);
PREPARE v18_prepared_statement FROM @v18_statement;
EXECUTE v18_prepared_statement;
DEALLOCATE PREPARE v18_prepared_statement;
