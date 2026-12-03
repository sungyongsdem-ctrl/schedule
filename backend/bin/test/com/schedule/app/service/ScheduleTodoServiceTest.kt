package com.schedule.app.service

import com.schedule.app.domain.JtsUser
import com.schedule.app.dto.AddScheduleTodoRequest
import com.schedule.app.dto.UpdateScheduleTodoRequest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.jdbc.core.JdbcTemplate

class ScheduleTodoServiceTest {
    @Test
    fun `completion update persists Y for a task`() {
        val jdbcTemplate = Mockito.mock(JdbcTemplate::class.java)
        val scheduleService = Mockito.mock(ScheduleService::class.java)
        Mockito.`when`(
            jdbcTemplate.queryForList(
                """
                    SELECT TODO_JOB_SE_CD FROM jts_todo_job
                    WHERE JOB_SEQ = ? AND USER_SEQ = ? AND TODO_JOB_SEQ = ?
                """.trimIndent(),
                String::class.java,
                "88",
                "1",
                "20"
            )
        ).thenReturn(listOf("T"))

        ScheduleTodoService(jdbcTemplate, scheduleService).updateCompletion(
            88,
            JtsUser(userSeq = 1),
            "20",
            UpdateScheduleTodoRequest(cmpltYn = "Y"),
            "127.0.0.1"
        )

        Mockito.verify(jdbcTemplate).update(
            Mockito.eq("""
                UPDATE jts_todo_job
                SET CMPLT_YN = ?, SYS_UPD_USER = ?, SYS_UPD_IP = ?, SYS_UPD_DT = ?
                WHERE JOB_SEQ = ? AND USER_SEQ = ? AND TODO_JOB_SEQ = ?
            """.trimIndent()),
            Mockito.eq("Y"),
            Mockito.eq("1"),
            Mockito.eq("127.0.0.1"),
            Mockito.anyString(),
            Mockito.eq("88"),
            Mockito.eq("1"),
            Mockito.eq("20")
        )
    }

    @Test
    fun `selecting a group adds its nested TODO descendants`() {
        val jdbcTemplate = Mockito.mock(JdbcTemplate::class.java)
        val scheduleService = Mockito.mock(ScheduleService::class.java)
        val user = JtsUser(userSeq = 1)
        val templateQuery = """
            SELECT TODO_JOB_SEQ, UP_TODO_JOB_SEQ, TODO_JOB_SE_CD, TODO_JOB_TITLE,
                   TODO_ST_DTTM, TODO_END_DTTM, TODO_RATIO, TODO_ORD, PUBLIC_YN
            FROM jts_todo_tmplt
            WHERE USER_SEQ = ? AND JOB_SEQ = ?
            ORDER BY TODO_ORD, TODO_JOB_SEQ
        """.trimIndent()
        val templateRows = listOf(
            mapOf(
                "TODO_JOB_SEQ" to "10",
                "UP_TODO_JOB_SEQ" to "0",
                "TODO_JOB_SE_CD" to "G",
                "TODO_JOB_TITLE" to "Group",
                "TODO_ST_DTTM" to "00000000000000",
                "TODO_END_DTTM" to "00000000000000",
                "TODO_RATIO" to 0,
                "TODO_ORD" to 1,
                "PUBLIC_YN" to "N"
            ),
            mapOf(
                "TODO_JOB_SEQ" to "11",
                "UP_TODO_JOB_SEQ" to "10",
                "TODO_JOB_SE_CD" to "T",
                "TODO_JOB_TITLE" to "Task one",
                "TODO_ST_DTTM" to "00000000000000",
                "TODO_END_DTTM" to "00000000000000",
                "TODO_RATIO" to 0,
                "TODO_ORD" to 1,
                "PUBLIC_YN" to "N"
            ),
            mapOf(
                "TODO_JOB_SEQ" to "12",
                "UP_TODO_JOB_SEQ" to "10",
                "TODO_JOB_SE_CD" to "G",
                "TODO_JOB_TITLE" to "Nested group",
                "TODO_ST_DTTM" to "00000000000000",
                "TODO_END_DTTM" to "00000000000000",
                "TODO_RATIO" to 0,
                "TODO_ORD" to 2,
                "PUBLIC_YN" to "N"
            ),
            mapOf(
                "TODO_JOB_SEQ" to "13",
                "UP_TODO_JOB_SEQ" to "12",
                "TODO_JOB_SE_CD" to "T",
                "TODO_JOB_TITLE" to "Task two",
                "TODO_ST_DTTM" to "00000000000000",
                "TODO_END_DTTM" to "00000000000000",
                "TODO_RATIO" to 0,
                "TODO_ORD" to 1,
                "PUBLIC_YN" to "N"
            )
        )
        Mockito.`when`(jdbcTemplate.queryForList(templateQuery, "1", "0"))
            .thenReturn(templateRows)
        Mockito.`when`(
            jdbcTemplate.queryForObject(
                """
                    SELECT COALESCE(MAX(CAST(TODO_JOB_SEQ AS UNSIGNED)), 0)
                    FROM jts_todo_job WHERE JOB_SEQ = ? AND USER_SEQ = ?
                """.trimIndent(),
                Long::class.java,
                "88",
                "1"
            )
        ).thenReturn(0L)
        Mockito.`when`(
            jdbcTemplate.queryForObject(
                """
                    SELECT COALESCE(MAX(TODO_ORD), 0)
                    FROM jts_todo_job
                    WHERE JOB_SEQ = ? AND USER_SEQ = ?
                      AND COALESCE(UP_TODO_JOB_SEQ, '0') = '0'
                """.trimIndent(),
                Long::class.java,
                "88",
                "1"
            )
        ).thenReturn(0L)

        val added = ScheduleTodoService(jdbcTemplate, scheduleService).add(
            88,
            user,
            AddScheduleTodoRequest(todoTmpltJobSeq = "0", todoJobSeq = "10"),
            "127.0.0.1"
        )

        assertEquals(
            listOf("Group", "Task one", "Nested group", "Task two"),
            added.map { it.todoTitle }
        )
        assertEquals(listOf("G", "T", "G", "T"), added.map { it.todoJobSeCd })
        assertEquals("0", added.first().upTodoJobSeq)
        assertEquals(added[0].todoJobSeq, added[1].upTodoJobSeq)
        assertEquals(added[2].todoJobSeq, added[3].upTodoJobSeq)
        Mockito.verify(scheduleService).getSchedule(88, user)
    }
}
