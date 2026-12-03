CREATE TABLE IF NOT EXISTS jts_job_mbr (
    JOB_SEQ INT(11) NOT NULL,
    USER_SEQ INT(11) NOT NULL,
    MBR_SE_CD VARCHAR(3),
    JOIN_DT VARCHAR(14),
    JOIN_YN VARCHAR(1),
    SYS_REG_USER VARCHAR(20),
    SYS_REG_IP VARCHAR(20),
    SYS_REG_DT DATE,
    SYS_UPD_USER VARCHAR(20),
    SYS_UPD_IP VARCHAR(20),
    SYS_UPD_DT DATE,
    PRIMARY KEY (JOB_SEQ, USER_SEQ)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO jts_job_mbr (
    JOB_SEQ, USER_SEQ, MBR_SE_CD, JOIN_DT, JOIN_YN,
    SYS_REG_USER, SYS_REG_IP, SYS_REG_DT, SYS_UPD_USER, SYS_UPD_IP, SYS_UPD_DT
)
SELECT CAST(job.JOB_SEQ AS UNSIGNED), sp.user_id, '01',
       DATE_FORMAT(NOW(), '%Y%m%d%H%i%s'), 'Y',
       CAST(job.USER_SEQ AS CHAR), '127.0.0.1', NOW(),
       CAST(job.USER_SEQ AS CHAR), '127.0.0.1', NOW()
FROM schedules s
INNER JOIN schedule_participants sp ON sp.schedule_id = s.id
INNER JOIN jts_job_tmplt job
    ON job.JOB_SEQ = CAST(s.id AS CHAR)
   AND job.USER_SEQ = CAST(s.created_by_id AS CHAR)
INNER JOIN jts_user u ON u.USER_SEQ = CAST(sp.user_id AS CHAR)
WHERE sp.user_id <> s.created_by_id;
