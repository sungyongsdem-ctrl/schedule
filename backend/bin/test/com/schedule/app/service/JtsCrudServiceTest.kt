package com.schedule.app.service

import com.schedule.app.domain.JtsUser
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.security.crypto.password.PasswordEncoder

class JtsCrudServiceTest {
    private val parentExistsSql =
        "SELECT TODO_JOB_SEQ FROM jts_todo_tmplt WHERE USER_SEQ = ? AND JOB_SEQ = ? AND TODO_JOB_SEQ = ?"
    private val parentTypeSql =
        "SELECT TODO_JOB_SE_CD FROM jts_todo_tmplt WHERE USER_SEQ = ? AND JOB_SEQ = ? AND TODO_JOB_SEQ = ?"

    @Test
    fun `creates a job template with the daily inclusion column`() {
        val jdbcTemplate = Mockito.mock(JdbcTemplate::class.java)
        Mockito.`when`(
            jdbcTemplate.queryForList(
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyString()
            )
        ).thenReturn(listOf(mapOf("JOB_SEQ" to "123", "DAILY_IN_YN" to "N")))

        val created = JtsCrudService(
            jdbcTemplate,
            Mockito.mock(PasswordEncoder::class.java)
        ).create(
            "job-templates",
            JtsUser(userSeq = 1),
            mapOf(
                "JOB_SEQ" to "123",
                "UP_JOB_SEQ" to "0",
                "COWORK_SEQ" to "0",
                "JOB_NM" to "New plan",
                "JOB_DTL" to "",
                "JOB_LOC" to "",
                "JOB_SE_CD" to "DS",
                "JOB_ST_DT" to "20261201",
                "JOB_END_DT" to "20261201",
                "JOB_ST_DTTM" to "20261201090000",
                "JOB_END_DTTM" to "20261201100000",
                "PUBLIC_YN" to "N",
                "DAY_SE_APLY_DT" to "20261201000000",
                "REP_SE_CD" to "",
                "REP_SPCL_APLY_DT1" to "",
                "REP_SPCL_APLY_DT2" to "",
                "REP_SPCL_APLY_DT3" to "",
                "JOB_APLY_YN" to "N",
                "MON_IN_YN" to "N",
                "TUE_IN_YN" to "N",
                "WED_IN_YN" to "N",
                "THU_IN_YN" to "N",
                "FRI_IN_YN" to "N",
                "SAT_IN_YN" to "N",
                "SUN_IN_YN" to "N",
                "DAILY_IN_YN" to "N",
                "MAIN_JOB_YN" to "Y"
            ),
            "127.0.0.1"
        )

        assertEquals("N", created["DAILY_IN_YN"])
    }

    @Test
    fun `does not allow adding a child under a TODO`() {
        val jdbcTemplate = Mockito.mock(JdbcTemplate::class.java)
        Mockito.`when`(
            jdbcTemplate.queryForList(
                parentExistsSql,
                String::class.java,
                "1",
                "0",
                "10"
            )
        ).thenReturn(listOf("10"))
        Mockito.`when`(
            jdbcTemplate.queryForList(
                parentTypeSql,
                String::class.java,
                "1",
                "0",
                "10"
            )
        ).thenReturn(listOf("T"))

        val error = assertThrows(IllegalArgumentException::class.java) {
            createChild(jdbcTemplate)
        }

        assertEquals("그룹 아래에만 하위 할일을 추가할 수 있습니다", error.message)
    }

    @Test
    fun `allows adding a child under a group`() {
        val jdbcTemplate = Mockito.mock(JdbcTemplate::class.java)
        Mockito.`when`(
            jdbcTemplate.queryForList(
                parentExistsSql,
                String::class.java,
                "1",
                "0",
                "10"
            )
        ).thenReturn(listOf("10"))
        Mockito.`when`(
            jdbcTemplate.queryForList(
                parentTypeSql,
                String::class.java,
                "1",
                "0",
                "10"
            )
        ).thenReturn(listOf("G"))
        Mockito.`when`(
            jdbcTemplate.queryForList(
                "SELECT JOB_SEQ, USER_SEQ, TODO_JOB_SEQ, UP_TODO_JOB_SEQ, TODO_JOB_SE_CD, TODO_ST_DT, TODO_END_DT, TODO_ST_DTTM, TODO_END_DTTM, TODO_JOB_TITLE, TODO_RATIO, TODO_ORD, PUBLIC_YN, SYS_REG_USER, SYS_REG_IP, SYS_REG_DT, SYS_UPD_USER, SYS_UPD_IP, SYS_UPD_DT FROM jts_todo_tmplt WHERE JOB_SEQ = ? AND USER_SEQ = ? AND TODO_JOB_SEQ = ?",
                "0",
                "1",
                "11"
            )
        ).thenReturn(listOf(mapOf("TODO_JOB_SE_CD" to "T")))

        val created = createChild(jdbcTemplate)

        assertEquals("T", created["TODO_JOB_SE_CD"])
    }

    private fun createChild(jdbcTemplate: JdbcTemplate): Map<String, Any?> =
        JtsCrudService(jdbcTemplate, Mockito.mock(PasswordEncoder::class.java)).create(
            "todo-templates",
            JtsUser(userSeq = 1),
            mapOf(
                "JOB_SEQ" to "0",
                "TODO_JOB_SEQ" to "11",
                "UP_TODO_JOB_SEQ" to "10",
                "TODO_JOB_SE_CD" to "T",
                "TODO_JOB_TITLE" to "하위 할일",
                "TODO_RATIO" to 0,
                "TODO_ORD" to 1
            ),
            "127.0.0.1"
        )
}
