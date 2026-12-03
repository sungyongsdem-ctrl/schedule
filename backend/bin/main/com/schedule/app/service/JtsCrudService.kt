package com.schedule.app.service

import com.schedule.app.domain.JtsUser
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class JtsTable(
    val tableName: String,
    val columns: Set<String>,
    val primaryKeys: List<String>,
    val requiredColumns: Set<String>
)

@Service
@Transactional
class JtsCrudService(
    private val jdbcTemplate: JdbcTemplate,
    private val passwordEncoder: PasswordEncoder
) {
    private val auditTimestampFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss", Locale.ROOT)
    private val auditColumns = setOf(
        "SYS_REG_USER", "SYS_REG_IP", "SYS_REG_DT",
        "SYS_UPD_USER", "SYS_UPD_IP", "SYS_UPD_DT"
    )
    private val hiddenColumns = setOf("USER_PWD", "CVAL")
    private val tables = mapOf(
        "users" to table(
            "jts_user",
            "USER_SEQ USER_ID USER_SE_CD USER_PWD USER_NM BRDT MBL_TNENC HOME_TELNO OFFICE_TELNO FAX_NO HOME_ADDR HOME_ADDR_DTL ZIP CVAL DVAL REG_DT EMENC LOCK_AT LOCK_CNT LOCK_LAST_PNTTM START_TELNO MIDDLE_TELNO END_TELNO USE_YN",
            listOf("USER_SEQ"),
            "USER_ID USER_SE_CD USER_PWD USER_NM MBL_TNENC HOME_TELNO OFFICE_TELNO FAX_NO ZIP CVAL DVAL REG_DT EMENC LOCK_AT LOCK_CNT LOCK_LAST_PNTTM START_TELNO MIDDLE_TELNO END_TELNO USE_YN"
        ),
        "job-templates" to table(
            "jts_job_tmplt",
            "JOB_SEQ USER_SEQ UP_JOB_SEQ COWORK_SEQ JOB_NM JOB_DTL JOB_LOC JOB_SE_CD JOB_ST_DT JOB_END_DT JOB_ST_DTTM JOB_END_DTTM PUBLIC_YN DAY_SE_APLY_DT REP_SE_CD REP_SPCL_APLY_DT1 REP_SPCL_APLY_DT2 REP_SPCL_APLY_DT3 JOB_APLY_YN MON_IN_YN TUE_IN_YN WED_IN_YN THU_IN_YN FRI_IN_YN SAT_IN_YN SUN_IN_YN DAILY_IN_YN MAIN_JOB_YN",
            listOf("JOB_SEQ", "USER_SEQ"),
            "UP_JOB_SEQ COWORK_SEQ JOB_NM JOB_DTL JOB_LOC JOB_SE_CD JOB_ST_DT JOB_END_DT JOB_ST_DTTM JOB_END_DTTM PUBLIC_YN DAY_SE_APLY_DT REP_SE_CD REP_SPCL_APLY_DT1 REP_SPCL_APLY_DT2 REP_SPCL_APLY_DT3 JOB_APLY_YN MON_IN_YN TUE_IN_YN WED_IN_YN THU_IN_YN FRI_IN_YN SAT_IN_YN SUN_IN_YN DAILY_IN_YN MAIN_JOB_YN"
        ),
        "todo-templates" to table(
            "jts_todo_tmplt",
            "JOB_SEQ USER_SEQ TODO_JOB_SEQ UP_TODO_JOB_SEQ TODO_JOB_SE_CD TODO_ST_DT TODO_END_DT TODO_ST_DTTM TODO_END_DTTM TODO_JOB_TITLE TODO_RATIO TODO_ORD PUBLIC_YN",
            listOf("JOB_SEQ", "USER_SEQ", "TODO_JOB_SEQ"),
            "UP_TODO_JOB_SEQ TODO_ST_DT TODO_END_DT TODO_ST_DTTM TODO_END_DTTM TODO_JOB_TITLE TODO_RATIO TODO_ORD PUBLIC_YN"
        ),
    )

    fun list(resource: String, user: JtsUser): List<Map<String, Any?>> {
        val table = resolve(resource)
        val columns = visibleColumns(table).joinToString(", ")
        if (table.tableName == "jts_todo_tmplt") {
            return jdbcTemplate.queryForList(
                "SELECT $columns FROM ${table.tableName} WHERE USER_SEQ = ? ORDER BY TODO_ORD, TODO_JOB_SEQ",
                user.userSeq.toString()
            )
        }
        return jdbcTemplate.queryForList(
            "SELECT $columns FROM ${table.tableName} WHERE USER_SEQ = ? ORDER BY ${table.primaryKeys.joinToString(", ")}",
            user.userSeq.toString()
        )
    }

    fun get(resource: String, user: JtsUser, suppliedKeys: Map<String, String>): Map<String, Any?> {
        val table = resolve(resource)
        val keys = normalizeKeys(table, user, suppliedKeys)
        return findOne(table, keys) ?: throw IllegalArgumentException("데이터를 찾을 수 없습니다")
    }

    fun create(
        resource: String,
        user: JtsUser,
        suppliedValues: Map<String, Any?>,
        remoteAddress: String
    ): Map<String, Any?> {
        val table = resolve(resource)
        val values = normalizeValues(table, suppliedValues, allowPrimaryKeys = true)
        val ownerId = user.userSeq.toString()
        values["USER_SEQ"]?.let {
            require(it.toString() == ownerId) { "USER_SEQ는 로그인 사용자와 일치해야 합니다" }
        }
        values["USER_SEQ"] = ownerId
        if (table.tableName == "jts_job_tmplt" && values["JOB_SEQ"] == null) {
            values["JOB_SEQ"] = nextJobTemplateSeq(ownerId)
        }
        if (table.tableName == "jts_todo_tmplt") {
            values["JOB_SEQ"] = values["JOB_SEQ"] ?: "0"
            if (values["TODO_JOB_SEQ"] == null) {
                values["TODO_JOB_SEQ"] = nextTodoTemplateSeq()
            }
            values["UP_TODO_JOB_SEQ"] = values["UP_TODO_JOB_SEQ"] ?: "0"
            values["TODO_JOB_SE_CD"] = values["TODO_JOB_SE_CD"] ?: "T"
            values["TODO_ST_DT"] = values["TODO_ST_DT"] ?: "00000000"
            values["TODO_END_DT"] = values["TODO_END_DT"] ?: "00000000"
            values["TODO_ST_DTTM"] = values["TODO_ST_DTTM"] ?: "00000000000000"
            values["TODO_END_DTTM"] = values["TODO_END_DTTM"] ?: "00000000000000"
            values["PUBLIC_YN"] = values["PUBLIC_YN"] ?: "N"
            validateTodoParent(
                ownerId,
                values["JOB_SEQ"].toString(),
                values["UP_TODO_JOB_SEQ"].toString()
            )
            validateTodoParentType(
                ownerId,
                values["JOB_SEQ"].toString(),
                values["UP_TODO_JOB_SEQ"].toString()
            )
            require(values["TODO_JOB_SEQ"].toString() != values["UP_TODO_JOB_SEQ"].toString()) {
                "할일을 자기 자신의 하위로 지정할 수 없습니다"
            }
            validateTodoType(values["TODO_JOB_SE_CD"]?.toString())
            validateTodoValues(values)
        }
        if (table.tableName == "jts_job_tmplt") {
            validateJobTemplateParent(ownerId, values["JOB_SEQ"].toString(), values["UP_JOB_SEQ"].toString())
            validateJobTemplateSeCd(values["JOB_SE_CD"]?.toString())
            values["JOB_APLY_YN"]?.let { require(it.toString() in setOf("Y", "N")) {
                "업무 적용 여부는 Y 또는 N이어야 합니다"
            } }
        }
        validateRequired(table, values, requireAll = true)
        encodePassword(values)
        addAuditFields(values, user, remoteAddress)

        val columns = values.keys.toList()
        val placeholders = columns.joinToString(", ") { "?" }
        jdbcTemplate.update(
            "INSERT INTO ${table.tableName} (${columns.joinToString(", ")}) VALUES ($placeholders)",
            *columns.map { values[it] }.toTypedArray()
        )
        return findOne(table, primaryKeyValues(table, values)) ?: error("생성한 데이터를 다시 조회할 수 없습니다")
    }

    fun update(
        resource: String,
        user: JtsUser,
        suppliedKeys: Map<String, String>,
        suppliedValues: Map<String, Any?>,
        remoteAddress: String
    ): Map<String, Any?> {
        val table = resolve(resource)
        val keys = normalizeKeys(table, user, suppliedKeys)
        val values = normalizeValues(table, suppliedValues, allowPrimaryKeys = false)
        require(values.isNotEmpty()) { "수정할 항목이 없습니다" }
        if (table.tableName == "jts_job_tmplt") {
            require("UP_JOB_SEQ" !in values) { "계획의 상위 단계는 수정할 수 없습니다" }
            values["JOB_SE_CD"]?.let { validateJobTemplateSeCd(it.toString()) }
            values["JOB_APLY_YN"]?.let { require(it.toString() in setOf("Y", "N")) {
                "업무 적용 여부는 Y 또는 N이어야 합니다"
            } }
        }
        if (table.tableName == "jts_todo_tmplt") {
            require("UP_TODO_JOB_SEQ" !in values) { "상위 할일은 수정할 수 없습니다" }
            values["TODO_JOB_SE_CD"]?.let {
                validateTodoType(it.toString())
                if (it.toString() == "T") {
                    validateTodoHasNoChildren(
                        keys.getValue("USER_SEQ").toString(),
                        keys.getValue("JOB_SEQ").toString(),
                        keys.getValue("TODO_JOB_SEQ").toString()
                    )
                }
            }
            validateTodoValues(values)
        }
        validateRequired(table, values, requireAll = false)
        encodePassword(values)
        addUpdateAuditFields(values, user, remoteAddress)

        val setClause = values.keys.joinToString(", ") { "$it = ?" }
        val whereClause = keys.keys.joinToString(" AND ") { "$it = ?" }
        val affected = jdbcTemplate.update(
            "UPDATE ${table.tableName} SET $setClause WHERE $whereClause",
            *(values.values + keys.values).toTypedArray()
        )
        if (affected == 0 && findOne(table, keys) == null) {
            throw IllegalArgumentException("데이터를 찾을 수 없습니다")
        }
        return findOne(table, keys) ?: throw IllegalArgumentException("데이터를 찾을 수 없습니다")
    }

    fun delete(resource: String, user: JtsUser, suppliedKeys: Map<String, String>) {
        val table = resolve(resource)
        val keys = normalizeKeys(table, user, suppliedKeys)
        if (table.tableName == "jts_job_tmplt") {
            require(findOne(table, keys) != null) { "데이터를 찾을 수 없습니다" }
            deleteJobTemplateTree(
                keys.getValue("USER_SEQ").toString(),
                keys.getValue("JOB_SEQ").toString()
            )
            return
        }
        if (table.tableName == "jts_todo_tmplt") {
            require(findOne(table, keys) != null) { "데이터를 찾을 수 없습니다" }
            deleteTodoTree(
                keys.getValue("USER_SEQ").toString(),
                keys.getValue("JOB_SEQ").toString(),
                keys.getValue("TODO_JOB_SEQ").toString()
            )
            return
        }
        val whereClause = keys.keys.joinToString(" AND ") { "$it = ?" }
        if (jdbcTemplate.update(
                "DELETE FROM ${table.tableName} WHERE $whereClause",
                *keys.values.toTypedArray()
            ) == 0
        ) {
            throw IllegalArgumentException("데이터를 찾을 수 없습니다")
        }
    }

    private fun findOne(table: JtsTable, keys: Map<String, Any?>): Map<String, Any?>? {
        val columns = visibleColumns(table).joinToString(", ")
        val whereClause = keys.keys.joinToString(" AND ") { "$it = ?" }
        return jdbcTemplate.queryForList(
            "SELECT $columns FROM ${table.tableName} WHERE $whereClause",
            *keys.values.toTypedArray()
        ).firstOrNull()
    }

    private fun findById(table: JtsTable, keys: Map<String, Any?>): Map<String, Any?>? {
        val columns = visibleColumns(table).joinToString(", ")
        val whereClause = keys.keys.joinToString(" AND ") { "$it = ?" }
        return jdbcTemplate.queryForList(

            "SELECT USER_SEQ, USER_ID, USER_SE_CD, USER_PWD, USER_NM, BRDT, MBL_TNENC, HOME_TELNO, FAX_NO, HOME_ADDR, HOME_ADDR_DTL" +
                    ", ZIP, CVAL, DVAL, REG_DT, EMENC, LOCK_AT, LOCK_CNT,  FROM ${table.tableName} WHERE $whereClause",
            *keys.values.toTypedArray()
        ).firstOrNull()
    }
    //findById
    //findByPhone
    //existsByPhone
    //findAllById

    private fun normalizeKeys(
        table: JtsTable,
        user: JtsUser,
        suppliedKeys: Map<String, String>
    ): Map<String, Any?> {
        val normalized = linkedMapOf<String, String>()
        suppliedKeys.forEach { (key, value) ->
            val column = key.uppercase(Locale.ROOT)
            require(column !in normalized) { "중복 기본키가 있습니다: $key" }
            normalized[column] = value
        }
        require(normalized.keys.all { it in table.primaryKeys && it != "USER_SEQ" }) {
            "기본키가 아닌 조회 조건이 포함되어 있습니다"
        }
        val requiredKeys = table.primaryKeys.filter { it != "USER_SEQ" }
        require(normalized.keys.containsAll(requiredKeys)) { "기본키가 모두 필요합니다" }
        val result = linkedMapOf<String, Any?>()
        table.primaryKeys.forEach { key ->
            result[key] = if (key == "USER_SEQ") user.userSeq.toString() else normalized.getValue(key)
        }
        return result
    }

    private fun normalizeValues(
        table: JtsTable,
        suppliedValues: Map<String, Any?>,
        allowPrimaryKeys: Boolean
    ): LinkedHashMap<String, Any?> {
        val normalized = LinkedHashMap<String, Any?>()
        suppliedValues.forEach { (key, value) ->
            val column = key.uppercase(Locale.ROOT)
            require(column in table.columns) { "허용되지 않은 컬럼입니다: $key" }
            require(column !in auditColumns) { "시스템 감사 컬럼은 직접 설정할 수 없습니다: $key" }
            require(allowPrimaryKeys || column !in table.primaryKeys) { "기본키는 수정할 수 없습니다: $key" }
            require(column !in normalized) { "중복 컬럼이 있습니다: $key" }
            normalized[column] = value
        }
        return normalized
    }

    private fun validateRequired(
        table: JtsTable,
        values: Map<String, Any?>,
        requireAll: Boolean
    ) {
        val required = if (requireAll) {
            table.requiredColumns + table.primaryKeys.filter { it != "USER_SEQ" }
        } else {
            values.keys.filter { it in table.requiredColumns }
        }
        val missing = required.filter { values[it] == null }
        require(missing.isEmpty()) { "필수 컬럼이 필요합니다: ${missing.joinToString(", ")}" }
    }

    private fun encodePassword(values: MutableMap<String, Any?>) {
        values["USER_PWD"]?.let { values["USER_PWD"] = passwordEncoder.encode(it.toString()) }
    }

    private fun addAuditFields(values: MutableMap<String, Any?>, user: JtsUser, remoteAddress: String) {
        val now = LocalDateTime.now()
        values["SYS_REG_USER"] = user.userSeq.toString()
        values["SYS_REG_IP"] = remoteAddress
        values["SYS_REG_DT"] = now.format(auditTimestampFormatter)
        addUpdateAuditFields(values, user, remoteAddress, now)
    }

    private fun addUpdateAuditFields(
        values: MutableMap<String, Any?>,
        user: JtsUser,
        remoteAddress: String,
        now: LocalDateTime = LocalDateTime.now()
    ) {
        values["SYS_UPD_USER"] = user.userSeq.toString()
        values["SYS_UPD_IP"] = remoteAddress
        values["SYS_UPD_DT"] = now.format(auditTimestampFormatter)
    }

    private fun primaryKeyValues(table: JtsTable, values: Map<String, Any?>): Map<String, Any?> =
        table.primaryKeys.associateWith { key -> values.getValue(key) }

    private fun nextJobTemplateSeq(userSeq: String): String {
        val nextSeq = jdbcTemplate.queryForObject(
            "SELECT COALESCE(MAX(CAST(JOB_SEQ AS UNSIGNED)), 0) + 1 FROM jts_job_tmplt WHERE USER_SEQ = ?",
            Long::class.java,
            userSeq
        )
        return nextSeq.toString()
    }

    private fun nextTodoTemplateSeq(): String {
        val nextSeq = jdbcTemplate.queryForObject(
            "SELECT COALESCE(MAX(CAST(TODO_JOB_SEQ AS UNSIGNED)), 0) + 1 FROM jts_todo_tmplt",
            Long::class.java
        )
        return nextSeq.toString()
    }

    private fun validateTodoParent(userSeq: String, jobSeq: String, parentTodoSeq: String) {
        if (parentTodoSeq == "0") return
        val parent = jdbcTemplate.queryForList(
            "SELECT TODO_JOB_SEQ FROM jts_todo_tmplt WHERE USER_SEQ = ? AND JOB_SEQ = ? AND TODO_JOB_SEQ = ?",
            String::class.java,
            userSeq,
            jobSeq,
            parentTodoSeq
        ).firstOrNull()
        require(parent != null) { "상위 할일을 찾을 수 없습니다" }
    }

    private fun validateTodoParentType(userSeq: String, jobSeq: String, parentTodoSeq: String) {
        if (parentTodoSeq == "0") return
        val parentType = jdbcTemplate.queryForList(
            "SELECT TODO_JOB_SE_CD FROM jts_todo_tmplt WHERE USER_SEQ = ? AND JOB_SEQ = ? AND TODO_JOB_SEQ = ?",
            String::class.java,
            userSeq,
            jobSeq,
            parentTodoSeq
        ).firstOrNull()
        require(parentType == "G") { "그룹 아래에만 하위 할일을 추가할 수 있습니다" }
    }

    private fun validateTodoHasNoChildren(userSeq: String, jobSeq: String, todoJobSeq: String) {
        val hasChildren = jdbcTemplate.queryForList(
            "SELECT TODO_JOB_SEQ FROM jts_todo_tmplt WHERE USER_SEQ = ? AND JOB_SEQ = ? AND UP_TODO_JOB_SEQ = ?",
            String::class.java,
            userSeq,
            jobSeq,
            todoJobSeq
        ).isNotEmpty()
        require(!hasChildren) { "하위 할일이 있는 그룹은 할일로 변경할 수 없습니다" }
    }

    private fun validateTodoType(todoJobSeCd: String?) {
        require(todoJobSeCd in setOf("G", "T")) { "할일 구분 코드는 G 또는 T여야 합니다" }
    }

    private fun validateTodoValues(values: MutableMap<String, Any?>) {
        values["TODO_JOB_TITLE"]?.let {
            val title = it.toString().trim()
            require(title.isNotEmpty()) { "할일 제목을 입력하세요" }
            require(title.length <= 1000) { "할일 제목은 1000자 이하여야 합니다" }
            values["TODO_JOB_TITLE"] = title
        }
        values["TODO_RATIO"]?.let {
            val ratio = it.toString().toBigDecimalOrNull()
                ?: throw IllegalArgumentException("업무 비중은 숫자여야 합니다")
            require(ratio >= java.math.BigDecimal.ZERO && ratio <= java.math.BigDecimal("100")) {
                "업무 비중은 0에서 100 사이여야 합니다"
            }
            require(ratio.scale() <= 2) { "업무 비중은 소수점 둘째 자리까지 입력할 수 있습니다" }
            values["TODO_RATIO"] = ratio
        }
        values["TODO_ORD"]?.let {
            val order = it.toString().toIntOrNull()
                ?: throw IllegalArgumentException("할일 순서는 정수여야 합니다")
            require(order >= 1) { "할일 순서는 1 이상이어야 합니다" }
            values["TODO_ORD"] = order
        }
    }

    private fun deleteTodoTree(userSeq: String, jobSeq: String, rootTodoSeq: String) {
        val orderedSeqs = mutableListOf(rootTodoSeq)
        val visitedSeqs = mutableSetOf(rootTodoSeq)
        var index = 0
        while (index < orderedSeqs.size) {
            val childSeqs = jdbcTemplate.queryForList(
                "SELECT TODO_JOB_SEQ FROM jts_todo_tmplt WHERE JOB_SEQ = ? AND USER_SEQ = ? AND UP_TODO_JOB_SEQ = ?",
                String::class.java,
                jobSeq,
                userSeq,
                orderedSeqs[index]
            )
            childSeqs.forEach { childSeq ->
                if (visitedSeqs.add(childSeq)) orderedSeqs.add(childSeq)
            }
            index++
        }

        orderedSeqs.asReversed().forEach { todoJobSeq ->
            jdbcTemplate.update(
                "DELETE FROM jts_todo_tmplt WHERE JOB_SEQ = ? AND USER_SEQ = ? AND TODO_JOB_SEQ = ?",
                jobSeq,
                userSeq,
                todoJobSeq
            )
        }
    }

    private fun validateJobTemplateParent(userSeq: String, jobSeq: String, parentSeq: String) {
        require(parentSeq != jobSeq) { "계획을 자기 자신의 하위로 지정할 수 없습니다" }
        if (parentSeq == "0") return

        val parentLevel = jdbcTemplate.queryForList(
            "SELECT UP_JOB_SEQ FROM jts_job_tmplt WHERE JOB_SEQ = ? AND USER_SEQ = ?",
            String::class.java,
            parentSeq,
            userSeq
        ).firstOrNull() ?: throw IllegalArgumentException("상위 계획을 찾을 수 없습니다")
        require(parentLevel == "0") { "계획은 최대 2단계까지만 등록할 수 있습니다" }
    }

    private fun validateJobTemplateSeCd(jobSeCd: String?) {
        require(jobSeCd in setOf("DS", "PS", "RS", "SS")) {
            "계획 구분 코드는 DS, PS, RS, SS 중 하나여야 합니다"
        }
    }

    private fun deleteJobTemplateTree(userSeq: String, rootSeq: String) {
        val orderedSeqs = mutableListOf(rootSeq)
        val visitedSeqs = mutableSetOf(rootSeq)
        var index = 0
        while (index < orderedSeqs.size) {
            val childSeqs = jdbcTemplate.queryForList(
                "SELECT JOB_SEQ FROM jts_job_tmplt WHERE USER_SEQ = ? AND UP_JOB_SEQ = ?",
                String::class.java,
                userSeq,
                orderedSeqs[index]
            )
            childSeqs.forEach { childSeq ->
                if (visitedSeqs.add(childSeq)) orderedSeqs.add(childSeq)
            }
            index++
        }

        orderedSeqs.asReversed().forEach { jobSeq ->
            jdbcTemplate.update(
                "DELETE FROM jts_job_tmplt WHERE USER_SEQ = ? AND JOB_SEQ = ?",
                userSeq,
                jobSeq
            )
        }
    }

    private fun visibleColumns(table: JtsTable): List<String> =
        table.columns.filterNot { it in hiddenColumns }

    private fun resolve(resource: String): JtsTable =
        tables[resource] ?: throw IllegalArgumentException("지원하지 않는 리소스입니다")

    private fun table(
        tableName: String,
        columns: String,
        primaryKeys: List<String>,
        requiredColumns: String
    ) = JtsTable(
        tableName = tableName,
        columns = (columns.split(' ') + auditColumns).toSet(),
        primaryKeys = primaryKeys,
        requiredColumns = requiredColumns.split(' ').toSet()
    )
}
