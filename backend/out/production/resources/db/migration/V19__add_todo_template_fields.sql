SET @v19_sql = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_tmplt' AND column_name = 'JOB_SEQ') = 0,
    'ALTER TABLE jts_todo_tmplt ADD COLUMN JOB_SEQ VARCHAR(20) NOT NULL DEFAULT ''0''',
    'SELECT 1'
);
PREPARE v19_stmt FROM @v19_sql;
EXECUTE v19_stmt;
DEALLOCATE PREPARE v19_stmt;

SET @v19_sql = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_tmplt' AND column_name = 'USER_SEQ') = 0,
    'ALTER TABLE jts_todo_tmplt ADD COLUMN USER_SEQ VARCHAR(20) NOT NULL DEFAULT ''0''',
    'SELECT 1'
);
PREPARE v19_stmt FROM @v19_sql;
EXECUTE v19_stmt;
DEALLOCATE PREPARE v19_stmt;

SET @v19_sql = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_tmplt' AND column_name = 'TODO_ST_DT') = 0,
    'ALTER TABLE jts_todo_tmplt ADD COLUMN TODO_ST_DT VARCHAR(8) NOT NULL DEFAULT ''00000000''',
    'SELECT 1'
);
PREPARE v19_stmt FROM @v19_sql;
EXECUTE v19_stmt;
DEALLOCATE PREPARE v19_stmt;

SET @v19_sql = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_tmplt' AND column_name = 'TODO_END_DT') = 0,
    'ALTER TABLE jts_todo_tmplt ADD COLUMN TODO_END_DT VARCHAR(8) NOT NULL DEFAULT ''00000000''',
    'SELECT 1'
);
PREPARE v19_stmt FROM @v19_sql;
EXECUTE v19_stmt;
DEALLOCATE PREPARE v19_stmt;

SET @v19_sql = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_tmplt' AND column_name = 'UP_TODO_JOB_SEQ') = 0,
    'ALTER TABLE jts_todo_tmplt ADD COLUMN UP_TODO_JOB_SEQ VARCHAR(20) NOT NULL DEFAULT ''0''',
    'SELECT 1'
);
PREPARE v19_stmt FROM @v19_sql;
EXECUTE v19_stmt;
DEALLOCATE PREPARE v19_stmt;

SET @v19_sql = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_tmplt' AND column_name = 'TODO_JOB_TITLE') = 0,
    'ALTER TABLE jts_todo_tmplt ADD COLUMN TODO_JOB_TITLE VARCHAR(1000) NULL',
    'SELECT 1'
);
PREPARE v19_stmt FROM @v19_sql;
EXECUTE v19_stmt;
DEALLOCATE PREPARE v19_stmt;

SET @v19_sql = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_tmplt' AND column_name = 'TODO_RATIO') = 0,
    'ALTER TABLE jts_todo_tmplt ADD COLUMN TODO_RATIO DECIMAL(5, 2) NOT NULL DEFAULT 0',
    'SELECT 1'
);
PREPARE v19_stmt FROM @v19_sql;
EXECUTE v19_stmt;
DEALLOCATE PREPARE v19_stmt;

SET @v19_sql = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_tmplt' AND column_name = 'TODO_ORD') = 0,
    'ALTER TABLE jts_todo_tmplt ADD COLUMN TODO_ORD INT NOT NULL DEFAULT 1',
    'SELECT 1'
);
PREPARE v19_stmt FROM @v19_sql;
EXECUTE v19_stmt;
DEALLOCATE PREPARE v19_stmt;

UPDATE jts_todo_tmplt
SET USER_SEQ = SYS_REG_USER
WHERE USER_SEQ = '0'
  AND SYS_REG_USER REGEXP '^[0-9]+$';

SET @v19_sql = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_tmplt' AND column_name = 'TODO_TITLE') > 0,
    'UPDATE jts_todo_tmplt SET TODO_JOB_TITLE = TODO_TITLE WHERE COALESCE(CHAR_LENGTH(TODO_JOB_TITLE), 0) = 0 AND TODO_TITLE IS NOT NULL',
    'SELECT 1'
);
PREPARE v19_stmt FROM @v19_sql;
EXECUTE v19_stmt;
DEALLOCATE PREPARE v19_stmt;

UPDATE jts_todo_tmplt SET TODO_JOB_TITLE = '' WHERE TODO_JOB_TITLE IS NULL;
UPDATE jts_todo_tmplt SET TODO_RATIO = 0 WHERE TODO_RATIO IS NULL;
UPDATE jts_todo_tmplt
SET TODO_ORD = CAST(TODO_JOB_SEQ AS UNSIGNED)
WHERE TODO_ORD IS NULL;

UPDATE jts_todo_tmplt
SET UP_TODO_JOB_SEQ = '0'
WHERE UP_TODO_JOB_SEQ IS NULL OR UP_TODO_JOB_SEQ = '';

ALTER TABLE jts_todo_tmplt
    MODIFY COLUMN UP_TODO_JOB_SEQ VARCHAR(20) NOT NULL DEFAULT '0',
    MODIFY COLUMN TODO_JOB_TITLE VARCHAR(1000) NOT NULL DEFAULT '',
    MODIFY COLUMN TODO_RATIO DECIMAL(5, 2) NOT NULL DEFAULT 0,
    MODIFY COLUMN TODO_ORD INT NOT NULL DEFAULT 1;

SET @v19_sql = IF(
    (SELECT COUNT(*) FROM information_schema.statistics
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_tmplt' AND index_name = 'idx_jts_todo_parent') = 0,
    'ALTER TABLE jts_todo_tmplt ADD KEY idx_jts_todo_parent (USER_SEQ, JOB_SEQ, UP_TODO_JOB_SEQ)',
    'SELECT 1'
);
PREPARE v19_stmt FROM @v19_sql;
EXECUTE v19_stmt;
DEALLOCATE PREPARE v19_stmt;
