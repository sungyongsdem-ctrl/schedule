SET @v9_statement = IF(
    EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'JTS_JOB'
          AND COLUMN_NAME = 'JOB_ST_SD_TSTP'
    ),
    'SET @v9_noop = 1',
    'ALTER TABLE JTS_JOB ADD COLUMN JOB_ST_SD_TSTP DATETIME(6) NULL'
);
PREPARE v9_prepared_statement FROM @v9_statement;
EXECUTE v9_prepared_statement;
DEALLOCATE PREPARE v9_prepared_statement;

SET @v9_statement = IF(
    EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'JTS_JOB'
          AND COLUMN_NAME = 'JOB_END_SD_TSTP'
    ),
    'SET @v9_noop = 1',
    'ALTER TABLE JTS_JOB ADD COLUMN JOB_END_SD_TSTP DATETIME(6) NULL'
);
PREPARE v9_prepared_statement FROM @v9_statement;
EXECUTE v9_prepared_statement;
DEALLOCATE PREPARE v9_prepared_statement;

SET @v9_statement = IF(
    EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'JTS_JOB'
          AND COLUMN_NAME = 'NATN_CD'
    ),
    'SET @v9_noop = 1',
    'ALTER TABLE JTS_JOB ADD COLUMN NATN_CD VARCHAR(3) NULL'
);
PREPARE v9_prepared_statement FROM @v9_statement;
EXECUTE v9_prepared_statement;
DEALLOCATE PREPARE v9_prepared_statement;
