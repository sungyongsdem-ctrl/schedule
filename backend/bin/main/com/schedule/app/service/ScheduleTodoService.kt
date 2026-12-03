package com.schedule.app.service

import com.schedule.app.domain.JtsUser
import com.schedule.app.dto.AddScheduleTodoRequest
import com.schedule.app.dto.ScheduleTodoDto
import com.schedule.app.dto.UpdateScheduleTodoRequest
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class TodoTemplateItem(
    val jobSeq: String,
    val todoJobSeq: String,
    val upTodoJobSeq: String,
    val type: String,
    val title: String,
    val order: Int,
    val startDateTime: String,
    val endDateTime: String,
    val ratio: Int,
    val publicYn: String
)

private data class TodoTemplateKey(val jobSeq: String, val todoJobSeq: String)

@Service
@Transactional
class ScheduleTodoService(
    private val jdbcTemplate: JdbcTemplate,
    private val scheduleService: ScheduleService
) {
    private val auditTimestampFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss", Locale.ROOT)

    fun list(scheduleId: Long, user: JtsUser): List<ScheduleTodoDto> {
        authorizeSchedule(scheduleId, user)
        return jdbcTemplate.query(
            """
                SELECT JOB_SEQ, TODO_JOB_SEQ, COALESCE(UP_TODO_JOB_SEQ, '0') AS UP_TODO_JOB_SEQ,
                       COALESCE(TODO_JOB_SE_CD, 'T') AS TODO_JOB_SE_CD,
                       COALESCE(TODO_TITLE, TODO_JOB_TITLE, '') AS TODO_TITLE,
                       TODO_TMPLT_JOB_SEQ, TMPLT_TODO_JOB_SEQ, TODO_GROUP_TITLE,
                       COALESCE(TODO_ORD, 0) AS TODO_ORD, COALESCE(CMPLT_YN, 'N') AS CMPLT_YN
                FROM jts_todo_job
                WHERE JOB_SEQ = ? AND USER_SEQ = ?
                ORDER BY CASE WHEN COALESCE(UP_TODO_JOB_SEQ, '0') = '0' THEN 0 ELSE 1 END,
                         TODO_ORD, TODO_JOB_SEQ
            """.trimIndent(),
            RowMapper { resultSet, _ ->
                ScheduleTodoDto(
                    jobSeq = resultSet.getString("JOB_SEQ"),
                    todoJobSeq = resultSet.getString("TODO_JOB_SEQ"),
                    upTodoJobSeq = resultSet.getString("UP_TODO_JOB_SEQ"),
                    todoJobSeCd = resultSet.getString("TODO_JOB_SE_CD"),
                    todoTitle = resultSet.getString("TODO_TITLE"),
                    todoTmpltJobSeq = resultSet.getString("TODO_TMPLT_JOB_SEQ"),
                    tmpltTodoJobSeq = resultSet.getString("TMPLT_TODO_JOB_SEQ"),
                    todoGroupTitle = resultSet.getString("TODO_GROUP_TITLE"),
                    todoOrd = resultSet.getInt("TODO_ORD"),
                    cmpltYn = resultSet.getString("CMPLT_YN")
                )
            },
            scheduleId.toString(),
            user.userSeq.toString()
        )
    }

    fun add(
        scheduleId: Long,
        user: JtsUser,
        request: AddScheduleTodoRequest,
        remoteAddress: String
    ): List<ScheduleTodoDto> {
        authorizeSchedule(scheduleId, user)
        val templateJobSeq = normalizeSequence(request.todoTmpltJobSeq, "계획")
        val templateTodoSeq = normalizeSequence(request.todoJobSeq, "할일")
        val userSeq = user.userSeq.toString()
        val templates = jdbcTemplate.queryForList(
            """
                SELECT TODO_JOB_SEQ, UP_TODO_JOB_SEQ, TODO_JOB_SE_CD, TODO_JOB_TITLE,
                       TODO_ST_DTTM, TODO_END_DTTM, TODO_RATIO, TODO_ORD, PUBLIC_YN
                FROM jts_todo_tmplt
                WHERE USER_SEQ = ? AND JOB_SEQ = ?
                ORDER BY TODO_ORD, TODO_JOB_SEQ
            """.trimIndent(),
            userSeq,
            templateJobSeq
        ).map { row ->
            TodoTemplateItem(
                jobSeq = templateJobSeq,
                todoJobSeq = row.requiredString("TODO_JOB_SEQ"),
                upTodoJobSeq = row["UP_TODO_JOB_SEQ"]?.toString() ?: "0",
                type = row["TODO_JOB_SE_CD"]?.toString() ?: "T",
                title = row.requiredString("TODO_JOB_TITLE").also {
                    require(it.length <= 200) { "할일 제목은 200자 이하여야 합니다" }
                },
                order = row["TODO_ORD"]?.toString()?.toIntOrNull()
                    ?: throw IllegalStateException("할일 순서가 올바르지 않습니다"),
                startDateTime = row["TODO_ST_DTTM"]?.toString() ?: "00000000000000",
                endDateTime = row["TODO_END_DTTM"]?.toString() ?: "00000000000000",
                ratio = row["TODO_RATIO"]?.toString()?.toBigDecimalOrNull()?.toInt() ?: 0,
                publicYn = row["PUBLIC_YN"]?.toString() ?: "N"
            )
        }
        val selected = templates.firstOrNull { it.todoJobSeq == templateTodoSeq }
            ?: throw IllegalArgumentException("선택한 계획 할일을 찾을 수 없습니다")
        require(selected.type in setOf("G", "T")) { "할일 구분 코드는 G 또는 T여야 합니다" }
        val selectedItems = if (selected.type == "G") {
            groupSubtree(selected, templates)
        } else {
            listOf(selected)
        }

        val scheduleSeq = scheduleId.toString()
        val existingBySource = jdbcTemplate.queryForList(
            """
                SELECT TODO_JOB_SEQ, TODO_TMPLT_JOB_SEQ, TMPLT_TODO_JOB_SEQ
                FROM jts_todo_job
                WHERE JOB_SEQ = ? AND USER_SEQ = ?
            """.trimIndent(),
            scheduleSeq,
            userSeq
        ).mapNotNull { row ->
            val sourceJobSeq = row["TODO_TMPLT_JOB_SEQ"]?.toString() ?: return@mapNotNull null
            val sourceTodoSeq = row["TMPLT_TODO_JOB_SEQ"]?.toString() ?: return@mapNotNull null
            TodoTemplateKey(sourceJobSeq, sourceTodoSeq) to row.requiredString("TODO_JOB_SEQ")
        }.toMap()
        var nextTodoSeq = jdbcTemplate.queryForObject(
            """
                SELECT COALESCE(MAX(CAST(TODO_JOB_SEQ AS UNSIGNED)), 0)
                FROM jts_todo_job WHERE JOB_SEQ = ? AND USER_SEQ = ?
            """.trimIndent(),
            Long::class.java,
            scheduleSeq,
            userSeq
        ) + 1
        var nextRootOrder = jdbcTemplate.queryForObject(
            """
                SELECT COALESCE(MAX(TODO_ORD), 0)
                FROM jts_todo_job
                WHERE JOB_SEQ = ? AND USER_SEQ = ?
                  AND COALESCE(UP_TODO_JOB_SEQ, '0') = '0'
            """.trimIndent(),
            Long::class.java,
            scheduleSeq,
            userSeq
        ) + 1
        val itemsByTemplateSeq = templates.associateBy { it.todoJobSeq }
        val dailySeqByTemplateSeq = mutableMapOf<String, String>()
        val result = mutableListOf<ScheduleTodoDto>()
        val timestamp = LocalDateTime.now().format(auditTimestampFormatter)

        selectedItems.forEach { item ->
            val sourceKey = TodoTemplateKey(item.jobSeq, item.todoJobSeq)
            val existingTodoSeq = existingBySource[sourceKey]
            val dailyTodoSeq = existingTodoSeq ?: nextTodoSeq++.toString()
            dailySeqByTemplateSeq[item.todoJobSeq] = dailyTodoSeq

            if (existingTodoSeq == null) {
                val isSelectedRoot = item.todoJobSeq == selected.todoJobSeq
                val parentDailySeq = if (isSelectedRoot) {
                    "0"
                } else {
                    dailySeqByTemplateSeq[item.upTodoJobSeq] ?: "0"
                }
                val parentTemplate = itemsByTemplateSeq[item.upTodoJobSeq]
                val groupTitle = parentTemplate?.takeIf { it.type == "G" }?.title
                val order = if (isSelectedRoot) {
                    require(nextRootOrder <= Int.MAX_VALUE) { "할일 순서가 허용 범위를 초과했습니다" }
                    nextRootOrder++.toInt()
                } else {
                    item.order
                }

                jdbcTemplate.update(
                    """
                        INSERT INTO jts_todo_job (
                            JOB_SEQ, USER_SEQ, TODO_JOB_SEQ, UP_TODO_JOB_SEQ, TODO_JOB_SE_CD,
                            TODO_TITLE, TODO_JOB_TITLE, TODO_JOB_CNTN, TODO_ST_DTTM, TODO_END_DTTM,
                            TODO_RATIO, TODO_ORD, PUBLIC_YN, TODO_TMPLT_JOB_SEQ, TMPLT_TODO_JOB_SEQ,
                            TODO_GROUP_TITLE, CMPLT_YN,
                            SYS_REG_USER, SYS_REG_IP, SYS_REG_DT, SYS_UPD_USER, SYS_UPD_IP, SYS_UPD_DT
                        ) VALUES (?, ?, ?, ?, ?, ?, ?, NULL, ?, ?, ?, ?, ?, ?, ?, ?, 'N', ?, ?, ?, ?, ?, ?)
                    """.trimIndent(),
                    scheduleSeq,
                    userSeq,
                    dailyTodoSeq,
                    parentDailySeq,
                    item.type,
                    item.title,
                    item.title,
                    item.startDateTime,
                    item.endDateTime,
                    item.ratio,
                    order,
                    item.publicYn,
                    item.jobSeq,
                    item.todoJobSeq,
                    groupTitle,
                    userSeq,
                    remoteAddress,
                    timestamp,
                    userSeq,
                    remoteAddress,
                    timestamp
                )
            }

            val isSelectedRoot = item.todoJobSeq == selected.todoJobSeq
            val parentDailySeq = if (isSelectedRoot) {
                "0"
            } else {
                dailySeqByTemplateSeq[item.upTodoJobSeq] ?: "0"
            }
            val parentTemplate = itemsByTemplateSeq[item.upTodoJobSeq]
            result.add(
                ScheduleTodoDto(
                    jobSeq = scheduleSeq,
                    todoJobSeq = dailyTodoSeq,
                    upTodoJobSeq = parentDailySeq,
                    todoJobSeCd = item.type,
                    todoTitle = item.title,
                    todoTmpltJobSeq = item.jobSeq,
                    tmpltTodoJobSeq = item.todoJobSeq,
                    todoGroupTitle = parentTemplate?.takeIf { it.type == "G" }?.title,
                    todoOrd = if (isSelectedRoot) (nextRootOrder - 1).toInt() else item.order,
                    cmpltYn = "N"
                )
            )
        }

        return result
    }

    fun updateCompletion(
        scheduleId: Long,
        user: JtsUser,
        todoJobSeq: String,
        request: UpdateScheduleTodoRequest,
        remoteAddress: String
    ) {
        authorizeSchedule(scheduleId, user)
        require(request.cmpltYn in setOf("Y", "N")) { "완료 여부는 Y 또는 N이어야 합니다" }
        val sequence = normalizeSequence(todoJobSeq, "할일")
        val type = jdbcTemplate.queryForList(
            """
                SELECT TODO_JOB_SE_CD FROM jts_todo_job
                WHERE JOB_SEQ = ? AND USER_SEQ = ? AND TODO_JOB_SEQ = ?
            """.trimIndent(),
            String::class.java,
            scheduleId.toString(),
            user.userSeq.toString(),
            sequence
        ).firstOrNull()
        require(type == "T") { "완료 상태는 일반 할일에만 설정할 수 있습니다" }

        jdbcTemplate.update(
            """
                UPDATE jts_todo_job
                SET CMPLT_YN = ?, SYS_UPD_USER = ?, SYS_UPD_IP = ?, SYS_UPD_DT = ?
                WHERE JOB_SEQ = ? AND USER_SEQ = ? AND TODO_JOB_SEQ = ?
            """.trimIndent(),
            request.cmpltYn,
            user.userSeq.toString(),
            remoteAddress,
            LocalDateTime.now().format(auditTimestampFormatter),
            scheduleId.toString(),
            user.userSeq.toString(),
            sequence
        )
    }

    fun delete(scheduleId: Long, user: JtsUser, todoJobSeq: String) {
        authorizeSchedule(scheduleId, user)
        val rootSeq = normalizeSequence(todoJobSeq, "할일")
        val orderedSequences = mutableListOf(rootSeq)
        val visited = mutableSetOf(rootSeq)
        var index = 0
        while (index < orderedSequences.size) {
            val childSequences = jdbcTemplate.queryForList(
                """
                    SELECT TODO_JOB_SEQ FROM jts_todo_job
                    WHERE JOB_SEQ = ? AND USER_SEQ = ? AND UP_TODO_JOB_SEQ = ?
                """.trimIndent(),
                String::class.java,
                scheduleId.toString(),
                user.userSeq.toString(),
                orderedSequences[index]
            )
            childSequences.forEach { childSeq ->
                if (visited.add(childSeq)) orderedSequences.add(childSeq)
            }
            index++
        }

        var deletedRoot = false
        orderedSequences.asReversed().forEach { sequence ->
            val affected = jdbcTemplate.update(
                """
                    DELETE FROM jts_todo_job
                    WHERE JOB_SEQ = ? AND USER_SEQ = ? AND TODO_JOB_SEQ = ?
                """.trimIndent(),
                scheduleId.toString(),
                user.userSeq.toString(),
                sequence
            )
            if (sequence == rootSeq) deletedRoot = affected > 0
        }
        require(deletedRoot) { "일정 할일을 찾을 수 없습니다" }
    }

    private fun groupSubtree(
        group: TodoTemplateItem,
        templates: List<TodoTemplateItem>
    ): List<TodoTemplateItem> {
        val childrenByParent = templates.groupBy { it.upTodoJobSeq }
        val result = mutableListOf(group)
        val pending = mutableListOf<TodoTemplateItem>()
        childrenByParent[group.todoJobSeq].orEmpty().asReversed().forEach(pending::add)
        val visited = mutableSetOf(group.todoJobSeq)

        while (pending.isNotEmpty()) {
            val item = pending.removeAt(pending.lastIndex)
            if (!visited.add(item.todoJobSeq)) continue
            require(item.type in setOf("G", "T")) { "할일 구분 코드는 G 또는 T여야 합니다" }
            result.add(item)
            if (item.type == "G") {
                childrenByParent[item.todoJobSeq].orEmpty().asReversed().forEach(pending::add)
            }
        }
        return result
    }

    private fun normalizeSequence(value: String, label: String): String {
        val sequence = value.trim()
        require(sequence.matches(Regex("\\d{1,20}"))) { "$label 번호가 올바르지 않습니다" }
        return sequence
    }

    private fun authorizeSchedule(scheduleId: Long, user: JtsUser) {
        scheduleService.getSchedule(scheduleId, user)
    }

    private fun Map<String, Any?>.requiredString(key: String): String =
        this[key]?.toString() ?: throw IllegalStateException("계획 할일의 $key 값이 비어 있습니다")
}
