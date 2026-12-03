SET @v20_sql = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = DATABASE() AND table_name = 'jts_todo_tmplt' AND column_name = 'TODO_JOB_SE_CD') = 0,
    'ALTER TABLE jts_todo_tmplt ADD COLUMN TODO_JOB_SE_CD VARCHAR(1) NOT NULL DEFAULT ''T''',
    'SELECT 1'
);
PREPARE v20_stmt FROM @v20_sql;
EXECUTE v20_stmt;
DEALLOCATE PREPARE v20_stmt;

UPDATE jts_todo_tmplt AS parent
JOIN jts_todo_tmplt AS child
  ON child.JOB_SEQ = parent.JOB_SEQ
 AND child.USER_SEQ = parent.USER_SEQ
 AND child.UP_TODO_JOB_SEQ = parent.TODO_JOB_SEQ
SET parent.TODO_JOB_SE_CD = 'G'
WHERE child.UP_TODO_JOB_SEQ <> '0';
