SET @v10_statement = IF(
    EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'JTS_JOB'
          AND COLUMN_NAME = 'TMPLT_JOB_SEQ'
    ),
    'SET @v10_noop = 1',
    'ALTER TABLE JTS_JOB ADD COLUMN TMPLT_JOB_SEQ VARCHAR(20) NULL AFTER UP_JOB_SEQ'
);
PREPARE v10_prepared_statement FROM @v10_statement;
EXECUTE v10_prepared_statement;
DEALLOCATE PREPARE v10_prepared_statement;
