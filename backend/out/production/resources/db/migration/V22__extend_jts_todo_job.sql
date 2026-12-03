SET @v22_sql = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_job' AND column_name = 'TODO_TMPLT_JOB_SEQ') = 0,
    'ALTER TABLE jts_todo_job ADD COLUMN TODO_TMPLT_JOB_SEQ VARCHAR(20) NULL',
    'SELECT 1'
);
PREPARE v22_stmt FROM @v22_sql;
EXECUTE v22_stmt;
DEALLOCATE PREPARE v22_stmt;

SET @v22_sql = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_job' AND column_name = 'TMPLT_TODO_JOB_SEQ') = 0,
    'ALTER TABLE jts_todo_job ADD COLUMN TMPLT_TODO_JOB_SEQ VARCHAR(20) NULL',
    'SELECT 1'
);
PREPARE v22_stmt FROM @v22_sql;
EXECUTE v22_stmt;
DEALLOCATE PREPARE v22_stmt;

SET @v22_sql = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_job' AND column_name = 'TODO_JOB_SE_CD') = 0,
    'ALTER TABLE jts_todo_job ADD COLUMN TODO_JOB_SE_CD VARCHAR(1) NOT NULL DEFAULT ''T''',
    'SELECT 1'
);
PREPARE v22_stmt FROM @v22_sql;
EXECUTE v22_stmt;
DEALLOCATE PREPARE v22_stmt;

SET @v22_sql = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_job' AND column_name = 'TODO_TITLE') = 0,
    'ALTER TABLE jts_todo_job ADD COLUMN TODO_TITLE VARCHAR(200) NULL',
    'SELECT 1'
);
PREPARE v22_stmt FROM @v22_sql;
EXECUTE v22_stmt;
DEALLOCATE PREPARE v22_stmt;

SET @v22_sql = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_job' AND column_name = 'TODO_ST_DTTM') = 0,
    'ALTER TABLE jts_todo_job ADD COLUMN TODO_ST_DTTM VARCHAR(14) NOT NULL DEFAULT ''00000000000000''',
    'SELECT 1'
);
PREPARE v22_stmt FROM @v22_sql;
EXECUTE v22_stmt;
DEALLOCATE PREPARE v22_stmt;

SET @v22_sql = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_job' AND column_name = 'TODO_END_DTTM') = 0,
    'ALTER TABLE jts_todo_job ADD COLUMN TODO_END_DTTM VARCHAR(14) NOT NULL DEFAULT ''00000000000000''',
    'SELECT 1'
);
PREPARE v22_stmt FROM @v22_sql;
EXECUTE v22_stmt;
DEALLOCATE PREPARE v22_stmt;

SET @v22_sql = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_job' AND column_name = 'TODO_RATIO') = 0,
    'ALTER TABLE jts_todo_job ADD COLUMN TODO_RATIO DECIMAL(5, 2) NOT NULL DEFAULT 0',
    'SELECT 1'
);
PREPARE v22_stmt FROM @v22_sql;
EXECUTE v22_stmt;
DEALLOCATE PREPARE v22_stmt;

SET @v22_sql = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_job' AND column_name = 'PUBLIC_YN') = 0,
    'ALTER TABLE jts_todo_job ADD COLUMN PUBLIC_YN VARCHAR(1) NOT NULL DEFAULT ''N''',
    'SELECT 1'
);
PREPARE v22_stmt FROM @v22_sql;
EXECUTE v22_stmt;
DEALLOCATE PREPARE v22_stmt;

SET @v22_sql = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_job' AND column_name = 'TODO_JOB_TITLE') = 0,
    'ALTER TABLE jts_todo_job ADD COLUMN TODO_JOB_TITLE VARCHAR(1000) NULL',
    'SELECT 1'
);
PREPARE v22_stmt FROM @v22_sql;
EXECUTE v22_stmt;
DEALLOCATE PREPARE v22_stmt;

SET @v22_sql = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_job' AND column_name = 'TODO_JOB_CNTN') = 0,
    'ALTER TABLE jts_todo_job ADD COLUMN TODO_JOB_CNTN VARCHAR(1000) NULL',
    'SELECT 1'
);
PREPARE v22_stmt FROM @v22_sql;
EXECUTE v22_stmt;
DEALLOCATE PREPARE v22_stmt;

SET @v22_sql = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_job' AND column_name = 'TODO_GROUP_TITLE') = 0,
    'ALTER TABLE jts_todo_job ADD COLUMN TODO_GROUP_TITLE VARCHAR(1000) NULL',
    'SELECT 1'
);
PREPARE v22_stmt FROM @v22_sql;
EXECUTE v22_stmt;
DEALLOCATE PREPARE v22_stmt;

SET @v22_sql = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_job' AND column_name = 'CMPLT_YN') = 0,
    'ALTER TABLE jts_todo_job ADD COLUMN CMPLT_YN VARCHAR(1) NOT NULL DEFAULT ''N''',
    'SELECT 1'
);
PREPARE v22_stmt FROM @v22_sql;
EXECUTE v22_stmt;
DEALLOCATE PREPARE v22_stmt;

SET @v22_sql = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_job' AND column_name = 'TODO_JOB_TITLE') > 0,
    'UPDATE jts_todo_job SET TODO_TITLE = LEFT(TODO_JOB_TITLE, 200) WHERE TODO_TITLE IS NULL AND TODO_JOB_TITLE IS NOT NULL',
    'SELECT 1'
);
PREPARE v22_stmt FROM @v22_sql;
EXECUTE v22_stmt;
DEALLOCATE PREPARE v22_stmt;

UPDATE jts_todo_job SET CMPLT_YN = 'N' WHERE CMPLT_YN IS NULL;

SET @v22_sql = IF(
    (SELECT COUNT(*) FROM information_schema.statistics
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_job'
       AND index_name = 'uk_jts_todo_job_template_source') = 0,
    'ALTER TABLE jts_todo_job ADD UNIQUE KEY uk_jts_todo_job_template_source (JOB_SEQ, USER_SEQ, TODO_TMPLT_JOB_SEQ, TMPLT_TODO_JOB_SEQ)',
    'SELECT 1'
);
PREPARE v22_stmt FROM @v22_sql;
EXECUTE v22_stmt;
DEALLOCATE PREPARE v22_stmt;
