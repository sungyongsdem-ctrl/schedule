package com.schedule.app.service

import com.schedule.app.domain.*
import com.schedule.app.domain.JtsJobTmplt
import com.schedule.app.dto.*
import com.schedule.app.repository.*
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.LocalTime
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Service
@Transactional
class ScheduleService(
    private val scheduleRepository: ScheduleRepository,
    private val userRepository: UserRepository,
    private val friendRepository: FriendRepository,
    private val chatRoomRepository: ChatRoomRepository,
    private val chatMessageRepository: ChatMessageRepository,
    private val scheduleTimeZoneResolver: ScheduleTimeZoneResolver
) {
    fun getSchedules(user: JtsUser, startDate: String, endDate: String): List<ScheduleDto> {
        if (startDate == endDate) {
            generateDailySchedulesFromPlans(user, LocalDate.parse(startDate))
        }
        return scheduleRepository.findJtsJobByUserAndDateRange(
            user.userSeq.toString(),
            startDate,
            endDate
        ).map(::toScheduleDto)
    }

    private fun generateDailySchedulesFromPlans(user: JtsUser, selectedDate: LocalDate) {

        val userJobs = scheduleRepository.findJtsJobByUserSeq(user.userSeq.toString(), selectedDate.toString())
        if (userJobs == null || userJobs.size <= 0) {
            val templates = scheduleRepository.findOwnedJobTemplates(user.userSeq.toString())
            templates.forEach { template ->
                val jobSeq = template.jobSeq ?: return@forEach
                /*if (scheduleRepository.existsAutoGenerationExclusion(
                        jobSeq,
                        user.userSeq.toString(),
                        selectedDate.toString()
                    )
                ) return@forEach*/
                if (template.jobAplyYn != "Y") return@forEach
                if (scheduleRepository.existsJtsJobByTemplateAndDate(
                        jobSeq,
                        user.userSeq.toString(),
                        selectedDate.toString()
                    )
                ) return@forEach
                if (template.dailyInYn != "Y" && !planMatchesDate(template, selectedDate)) return@forEach

                val scheduleType = when (template.jobSeCd) {
                    "PS" -> ScheduleType.PERIOD
                    "RS" -> ScheduleType.RECURRING
                    "SS" -> ScheduleType.SPECIAL
                    else -> ScheduleType.DAILY
                }
                val recurringType = when (template.repSeCd) {
                    "WR" -> RecurringType.WR
                    "MR" -> RecurringType.MR
                    "YR" -> RecurringType.YR
                    else -> RecurringType.DR
                }
                val weekdayCodes = listOf(
                    "MON" to template.monInYn,
                    "TUE" to template.tueInYn,
                    "WED" to template.wedInYn,
                    "THU" to template.thuInYn,
                    "FRI" to template.friInYn,
                    "SAT" to template.satInYn,
                    "SUN" to template.sunInYn,
                ).filter { it.second == "Y" }.map { it.first }
                val startTime = templateTime(template.jobStDttm, "09:00")
                val endTime = templateTime(template.jobEndDttm, "18:00")
                val scheduleTimeZone = scheduleTimeZoneResolver.resolve("Asia/Seoul")
                val job = JtsJob(
                    userSeq = user.userSeq.toString(),
                    upJobSeq = "0",
                    tmpltJobSeq = jobSeq,
                    jobNm = template.jobNm.orEmpty(),
                    jobDtl = template.jobDtl,
                    jobStDttm = toJtsDateTime(selectedDate.toString(), startTime),
                    jobEndDttm = toJtsDateTime(selectedDate.toString(), endTime),
                    jobStSdTstp = scheduleTimeZone.toUtc(selectedDate.toString(), startTime),
                    jobEndSdTstp = scheduleTimeZone.toUtc(selectedDate.toString(), endTime),
                    publicYn = template.publicYn ?: "N",
                    repSeCd = if (scheduleType == ScheduleType.RECURRING) recurringType.name else null,
                    repSpecialApplyDt1 = template.repSpclAplyDt1,
                    repSpecialApplyDt2 = template.repSpclAplyDt2,
                    repSpecialApplyDt3 = template.repSpclAplyDt3,
                    monInYn = if ("MON" in weekdayCodes) "Y" else "N",
                    tueInYn = if ("TUE" in weekdayCodes) "Y" else "N",
                    wedInYn = if ("WED" in weekdayCodes) "Y" else "N",
                    thuInYn = if ("THU" in weekdayCodes) "Y" else "N",
                    friInYn = if ("FRI" in weekdayCodes) "Y" else "N",
                    satInYn = if ("SAT" in weekdayCodes) "Y" else "N",
                    sunInYn = if ("SUN" in weekdayCodes) "Y" else "N",
                    prgrsRto = template.prgrsRto ?: "",
                    natnCd = scheduleTimeZone.countryCode,
                    sysRegUser = user.userSeq.toString(),
                    sysRegIp = "127.0.0.1",
                    sysUpdUser = user.userSeq.toString(),
                    sysUpdIp = "127.0.0.1"
                )
                check(scheduleRepository.insertJtsJob(job) == 1) {
                    "계획에 해당하는 일정을 저장하지 못했습니다"
                }
            }
        }
    }

    private fun templateTime(value: String?, fallback: String): String {
        val digits = value?.replace(Regex("[^0-9]"), "").orEmpty()
        return if (digits.length >= 12) {
            "${digits.substring(8, 10)}:${digits.substring(10, 12)}"
        } else fallback
    }

    private fun planMatchesDate(root: JtsJobTmplt, date: LocalDate): Boolean {
        val start = parseTemplateDate(root.jobStDt) ?: parseTemplateDate(root.jobStDttm?.take(8))
        val end = parseTemplateDate(root.jobEndDt) ?: parseTemplateDate(root.jobEndDttm?.take(8)) ?: start
        if (start != null && end != null && (date.isBefore(start) || date.isAfter(end))) {
            return false
        }

        return when (root.jobSeCd) {
            "DS" -> date == start
            "PS" -> start != null && end != null && !date.isBefore(start) && !date.isAfter(end)
            "RS" -> when (root.repSeCd) {
                "WR" -> when (date.dayOfWeek) {
                    java.time.DayOfWeek.MONDAY -> root.monInYn == "Y"
                    java.time.DayOfWeek.TUESDAY -> root.tueInYn == "Y"
                    java.time.DayOfWeek.WEDNESDAY -> root.wedInYn == "Y"
                    java.time.DayOfWeek.THURSDAY -> root.thuInYn == "Y"
                    java.time.DayOfWeek.FRIDAY -> root.friInYn == "Y"
                    java.time.DayOfWeek.SATURDAY -> root.satInYn == "Y"
                    java.time.DayOfWeek.SUNDAY -> root.sunInYn == "Y"
                }
                "MR" -> specialDatesMatch(root).contains(date.dayOfMonth)
                "YR" -> specialDatesMatch(root).contains(date.monthValue * 100 + date.dayOfMonth)
                else -> true
            }
            "SS" -> specialTemplateDates(root).let { dates ->
                if (dates.isNotEmpty()) date in dates else date == start
            }
            else -> date == start
        }
    }

    private fun specialDatesMatch(root: JtsJobTmplt): Set<Int> =
        listOfNotNull(root.repSpclAplyDt1, root.repSpclAplyDt2, root.repSpclAplyDt3)
            .mapNotNull(::parseTemplateDate)
            .map { date ->
                if (root.repSeCd == "YR") date.monthValue * 100 + date.dayOfMonth
                else date.dayOfMonth
            }
            .toSet()

    private fun specialTemplateDates(root: JtsJobTmplt): Set<LocalDate> =
        listOfNotNull(root.repSpclAplyDt1, root.repSpclAplyDt2, root.repSpclAplyDt3)
            .mapNotNull(::parseTemplateDate)
            .toSet()

    private fun parseTemplateDate(value: String?): LocalDate? {
        val text = value?.replace(Regex("[^0-9]"), "").orEmpty()
        if (text.length < 8) return null
        return runCatching {
            LocalDate.parse(text.substring(0, 8), DateTimeFormatter.BASIC_ISO_DATE)
        }.getOrNull()
    }

    private fun toScheduleDto(job: JtsJob): ScheduleDto {
        val startDate = toIsoDate(job.jobStDttm?.take(8))
            ?: throw IllegalStateException("JTS 일정의 시작일이 비어 있습니다")
        val endDate = toIsoDate(job.jobEndDttm?.take(8)) ?: startDate
        val id = job.jobSeq?.toLongOrNull()
            ?: throw IllegalStateException("JTS 일정 번호가 올바르지 않습니다")
        val ownerId = job.userSeq?.toLongOrNull()
            ?: throw IllegalStateException("JTS 일정 소유자 번호가 올바르지 않습니다")
        val owner = userRepository.findJtsUserBySeq(ownerId)
            .orElseThrow { IllegalStateException("JTS 일정 소유자를 찾을 수 없습니다") }
        val participantIds = (listOf(ownerId) + scheduleRepository.findJtsJobMemberUserIds(id.toString())).distinct()
        val participants = userRepository.findAllById(participantIds)
        check(participants.size == participantIds.size) { "JTS 일정 참여자 정보를 찾을 수 없습니다" }

        return ScheduleDto(
            id = id,
            parentId = toParentId(job.upJobSeq),
            title = job.jobNm.orEmpty(),
            description = job.jobDtl,
            type = ScheduleType.DAILY,
            startDate = startDate,
            endDate = endDate,
            startTime = toIsoTime(job.jobStDttm),
            endTime = toIsoTime(job.jobEndDttm),
            recurringType = when (job.repSeCd) {
                "WR" -> RecurringType.WR
                "MR" -> RecurringType.MR
                "YR" -> RecurringType.YR
                "DR" -> RecurringType.DR
                else -> null
            },
            recurringEndDate = null,
            recurringWeekdays = listOfNotNull(
                job.monInYn?.takeIf { it == "Y" }?.let { "MON" },
                job.tueInYn?.takeIf { it == "Y" }?.let { "TUE" },
                job.wedInYn?.takeIf { it == "Y" }?.let { "WED" },
                job.thuInYn?.takeIf { it == "Y" }?.let { "THU" },
                job.friInYn?.takeIf { it == "Y" }?.let { "FRI" },
                job.satInYn?.takeIf { it == "Y" }?.let { "SAT" },
                job.sunInYn?.takeIf { it == "Y" }?.let { "SUN" },
            ),
            repSpecialApplyDt1 = job.repSpecialApplyDt1,
            repSpecialApplyDt2 = job.repSpecialApplyDt2,
            repSpecialApplyDt3 = job.repSpecialApplyDt3,
            location = null,
            color = "#3b5bf7",
            progress = job.prgrsRto?.toIntOrNull(),
            createdBy = JtsUserDto.from(owner),
            participants = participants.map(JtsUserDto::from),
            chatRoomId = chatRoomRepository.findByJobSeq(id).map { it.id }.orElse(null),
            createdAt = toDtoTimestamp(job.sysRegDt),
            updatedAt = toDtoTimestamp(job.sysUpdDt)
        )
    }

    private fun toIsoDate(value: String?): String? {
        val date = value?.takeIf { it.isNotBlank() } ?: return null
        return if (date.matches(Regex("\\d{8}"))) {
            LocalDate.parse(date, DateTimeFormatter.BASIC_ISO_DATE).toString()
        } else {
            LocalDate.parse(date.take(10)).toString()
        }
    }

    private fun toIsoTime(value: String?): String? {
        val dateTime = value?.takeIf { it.isNotBlank() } ?: return null
        if (!dateTime.matches(Regex("\\d{12,14}"))) return null
        return "${dateTime.substring(8, 10)}:${dateTime.substring(10, 12)}"
    }

    private fun toDtoTimestamp(value: String?): String {
        val timestamp = value?.takeIf { it.isNotBlank() } ?: return LocalDateTime.now().toString()
        if (timestamp.matches(Regex("\\d{14}"))) {
            return LocalDateTime.parse(timestamp, DateTimeFormatter.ofPattern("yyyyMMddHHmmss")).toString()
        }
        return toIsoDate(timestamp)?.let { "${it}T00:00:00" } ?: LocalDateTime.now().toString()
    }

    fun createSchedule(user: JtsUser, req: ScheduleRequest): ScheduleDto {
        val invitedUsers = if (req.invitedUserIds.isNotEmpty())
            userRepository.findAllById(req.invitedUserIds) else emptyList()
        require(invitedUsers.size == req.invitedUserIds.distinct().size) {
            "초대할 사용자를 찾을 수 없습니다"
        }
        val templateJobSeq = req.templateJobSeq?.takeIf { it.isNotBlank() }
        val templateRows = templateJobSeq?.let { jobSeq ->
            scheduleRepository.findOwnedTopLevelJobTemplateTree(jobSeq, user.userSeq.toString())
        }.orEmpty()
        require(
            templateJobSeq == null ||
                templateRows.any { it.jobSeq == templateJobSeq && it.upJobSeq == "0" }
        ) { "선택한 최상위 계획을 찾을 수 없습니다" }
        val childTemplates = templateJobSeq?.let { jobSeq ->
            templateRows.filter { it.upJobSeq == jobSeq }
        }.orEmpty()

        val endDate = req.endDate?.takeIf { it.isNotBlank() } ?: req.startDate
        val progress = if (req.type == ScheduleType.PERIOD) 0 else null
        val scheduleTimeZone = scheduleTimeZoneResolver.resolve(req.timeZone)
        val weekdayCodes = req.recurringWeekdays.map { it.uppercase() }.toSet()
        val repSeCd = req.recurringType?.let {
            when (it) {
                RecurringType.DR, RecurringType.WEEKLY -> "DR"
                RecurringType.WR -> "WR"
                RecurringType.MR, RecurringType.MONTHLY -> "MR"
                RecurringType.YR, RecurringType.YEARLY -> "YR"
            }
        }
        val job = JtsJob(
            userSeq = user.userSeq.toString(),
            upJobSeq = "0",
            tmpltJobSeq = templateJobSeq,
            jobNm = req.title,
            jobDtl = req.description?.takeIf { it.isNotBlank() },
            jobStDttm = toJtsDateTime(req.startDate, req.startTime),
            jobEndDttm = toJtsDateTime(endDate, req.endTime),
            jobStSdTstp = scheduleTimeZone.toUtc(req.startDate, req.startTime),
            jobEndSdTstp = scheduleTimeZone.toUtc(endDate, req.endTime),
            publicYn = "Y",
            repSeCd = repSeCd,
            repSpecialApplyDt1 = req.repSpecialApplyDt1?.takeIf { it.isNotBlank() },
            repSpecialApplyDt2 = req.repSpecialApplyDt2?.takeIf { it.isNotBlank() },
            repSpecialApplyDt3 = req.repSpecialApplyDt3?.takeIf { it.isNotBlank() },
            monInYn = if ("MON" in weekdayCodes) "Y" else "N",
            tueInYn = if ("TUE" in weekdayCodes) "Y" else "N",
            wedInYn = if ("WED" in weekdayCodes) "Y" else "N",
            thuInYn = if ("THU" in weekdayCodes) "Y" else "N",
            friInYn = if ("FRI" in weekdayCodes) "Y" else "N",
            satInYn = if ("SAT" in weekdayCodes) "Y" else "N",
            sunInYn = if ("SUN" in weekdayCodes) "Y" else "N",
            prgrsRto = progress?.toString() ?: "",
            natnCd = scheduleTimeZone.countryCode,
            sysRegUser = user.userSeq.toString(),
            sysRegIp = "127.0.0.1",
            sysUpdUser = user.userSeq.toString(),
            sysUpdIp = "127.0.0.1"
        )
        check(scheduleRepository.insertJtsJob(job) == 1) { "JTS 일정을 저장하지 못했습니다" }
        val createdJobs = mutableListOf(job)
        val rootJobSeq = job.jobSeq
            ?: throw IllegalStateException("JTS 일정 번호가 비어 있습니다")
        childTemplates.forEach { template ->
            val (startDate, startTime) = toTemplateDateTime(
                template.jobStDttm,
                template.jobStDt,
                "시작"
            )
            val (childEndDate, childEndTime) = toTemplateDateTime(
                template.jobEndDttm,
                template.jobEndDt,
                "종료"
            )
            val childJob = JtsJob(
                userSeq = user.userSeq.toString(),
                upJobSeq = rootJobSeq,
                tmpltJobSeq = template.jobSeq,
                jobNm = template.jobNm,
                jobDtl = template.jobDtl,
                jobStDttm = toJtsDateTime(startDate, startTime),
                jobEndDttm = toJtsDateTime(childEndDate, childEndTime),
                jobStSdTstp = scheduleTimeZone.toUtc(startDate, startTime),
                jobEndSdTstp = scheduleTimeZone.toUtc(childEndDate, childEndTime),
                publicYn = template.publicYn,
                satInYn = template.satInYn,
                sunInYn = template.sunInYn,
                prgrsRto = template.prgrsRto,
                natnCd = scheduleTimeZone.countryCode,
                sysRegUser = user.userSeq.toString(),
                sysRegIp = "127.0.0.1",
                sysUpdUser = user.userSeq.toString(),
                sysUpdIp = "127.0.0.1"
            )
            check(scheduleRepository.insertJtsJob(childJob) == 1) {
                "하위 JTS 일정을 저장하지 못했습니다"
            }
            createdJobs.add(childJob)
        }
        createdJobs.forEach { createdJob ->
            invitedUsers
                .filter { it.userSeq != user.userSeq && it.userId.isNotBlank() }
                .forEach { participant ->
                    scheduleRepository.insertJtsJobMember(
                        createdJob.jobSeq
                            ?: throw IllegalStateException("JTS 일정 번호가 비어 있습니다"),
                        participant.userSeq.toString(),
                        user.userSeq.toString(),
                        "127.0.0.1"
                    )
                }
        }

        val savedJob = scheduleRepository.findJtsJobById(rootJobSeq)
            .orElseThrow { IllegalStateException("JTS 일정을 저장하지 못했습니다") }
        return toScheduleDto(savedJob)
    }

    fun getSchedule(scheduleId: Long, user: JtsUser): ScheduleDto {
        val jobSeq = scheduleId.toString()
        val job = scheduleRepository.findJtsJobById(jobSeq)
            .orElseThrow { IllegalArgumentException("일정을 찾을 수 없습니다") }
        require(scheduleRepository.existsJtsJobForUser(jobSeq, user.userSeq.toString())) {
            "일정 참여자만 조회할 수 있습니다"
        }
        return toScheduleDto(job)
    }

    fun updateSchedule(scheduleId: Long, currentUser: JtsUser, req: ScheduleEditRequest): ScheduleDto {
        val jobSeq = scheduleId.toString()
        val job = scheduleRepository.findJtsJobById(jobSeq)
            .orElseThrow { IllegalArgumentException("일정을 찾을 수 없습니다") }
        val ownerId = currentUser.userSeq.toString()
        require(job.userSeq == ownerId) { "소유자만 일정을 수정할 수 있습니다" }

        val title = req.title.trim()
        require(title.isNotEmpty()) { "제목을 입력하세요" }
        require(title.length <= 200) { "제목은 200자 이하여야 합니다" }
        require((req.description?.length ?: 0) <= 1000) { "설명은 1000자 이하여야 합니다" }
        require(req.startTime.isNotBlank()) { "시작 시간을 입력하세요" }
        require(req.endTime.isNotBlank()) { "종료 시간을 입력하세요" }
        LocalTime.parse(req.startTime)
        LocalTime.parse(req.endTime)

        val startDate = toIsoDate(job.jobStDttm?.take(8))
            ?: throw IllegalStateException("JTS 일정의 시작일이 비어 있습니다")
        val endDate = toIsoDate(job.jobEndDttm?.take(8)) ?: startDate
        val scheduleTimeZone = scheduleTimeZoneResolver.resolve(req.timeZone)

        job.jobNm = title
        job.jobDtl = req.description?.takeIf { it.isNotBlank() }
        job.jobStDttm = toJtsDateTime(startDate, req.startTime)
        job.jobEndDttm = toJtsDateTime(endDate, req.endTime)
        job.jobStSdTstp = scheduleTimeZone.toUtc(startDate, req.startTime)
        job.jobEndSdTstp = scheduleTimeZone.toUtc(endDate, req.endTime)
        job.natnCd = scheduleTimeZone.countryCode

        check(scheduleRepository.updateJtsJobDetails(job, ownerId) == 1) {
            "일정 내용을 수정하지 못했습니다"
        }
        val updatedJob = scheduleRepository.findJtsJobById(jobSeq)
            .orElseThrow { IllegalStateException("수정된 일정을 찾을 수 없습니다") }
        return toScheduleDto(updatedJob)
    }

    private fun toJtsDateTime(date: String, time: String?): String {
        val localTime = time?.takeIf { it.isNotBlank() }?.let(LocalTime::parse) ?: LocalTime.MIDNIGHT
        return LocalDate.parse(date).atTime(localTime).format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
    }

    private fun toTemplateDateTime(
        dateTimeValue: String?,
        dateValue: String?,
        label: String
    ): Pair<String, String> {
        val dateTime = dateTimeValue?.takeIf { it.isNotBlank() }
            ?: throw IllegalArgumentException("계획의 $label 일시가 비어 있습니다")
        require(dateTime.matches(Regex("\\d{12}|\\d{14}"))) {
            "계획의 $label 일시가 올바르지 않습니다"
        }
        val dateSource = dateTime.take(8)
        val date = toIsoDate(dateSource) ?: toIsoDate(dateValue)
            ?: throw IllegalArgumentException("계획의 $label 일자가 올바르지 않습니다")
        val seconds = if (dateTime.length == 14) dateTime.substring(12, 14) else "00"
        val time = "${dateTime.substring(8, 10)}:${dateTime.substring(10, 12)}:$seconds"
        return date to time
    }

    private fun toParentId(upJobSeq: String?): Long? {
        val parentSeq = upJobSeq?.takeIf { it.isNotBlank() && it != "0" } ?: return null
        return parentSeq.toLongOrNull()
            ?: throw IllegalStateException("JTS 일정의 상위 번호가 올바르지 않습니다")
    }

    fun inviteUsers(
        scheduleId: Long,
        currentUser: JtsUser,
        userIds: List<Long>,
        remoteAddress: String
    ): ScheduleDto {
        val job = scheduleRepository.findJtsJobById(scheduleId.toString())
            .orElseThrow { IllegalArgumentException("일정을 찾을 수 없습니다") }
        require(job.userSeq?.toLongOrNull() == currentUser.userSeq) {
            "JTS 일정 소유자만 친구를 초대할 수 있습니다"
        }
        require(userIds.isNotEmpty()) { "초대할 친구를 선택하세요" }
        val uniqueUserIds = userIds.distinct()
        val users = uniqueUserIds.map { userId ->
            require(userId != currentUser.userSeq) { "자기 자신은 초대할 수 없습니다" }
            require(friendRepository.existsByUserIdAndFriendUserId(currentUser.userSeq, userId)) {
                "친구만 일정에 초대할 수 있습니다"
            }
            userRepository.findJtsUserBySeq(userId)
                .orElseThrow { IllegalArgumentException("초대할 친구를 찾을 수 없습니다") }
        }
        users.forEach { participant ->
            scheduleRepository.insertJtsJobMember(
                job.jobSeq!!,
                participant.userSeq.toString(),
                currentUser.userSeq.toString(),
                remoteAddress
            )
        }
        val jobSeq = job.jobSeq!!.toLong()
        chatRoomRepository.findByJobSeq(jobSeq).orElseGet {
            chatRoomRepository.insert(ChatRoom(jobSeq = jobSeq), currentUser.userSeq.toString())
            chatRoomRepository.findByJobSeq(jobSeq)
                .orElseThrow { IllegalStateException("채팅방을 저장하지 못했습니다") }
        }
        return toScheduleDto(job)
    }

    fun updateProgress(scheduleId: Long, currentUser: JtsUser, progress: Int): ScheduleDto {
        val jobSeq = scheduleId.toString()
        val job = scheduleRepository.findJtsJobById(jobSeq)
            .orElseThrow { IllegalArgumentException("일정을 찾을 수 없습니다") }
        require(scheduleRepository.existsJtsJobForUser(jobSeq, currentUser.userSeq.toString())) {
            "참여자만 수정할 수 있습니다"
        }
        val ownerId = job.userSeq
            ?: throw IllegalStateException("JTS 일정 소유자 번호가 비어 있습니다")
        check(scheduleRepository.updateJtsJobProgress(jobSeq, ownerId, progress.coerceIn(0, 100)) == 1) {
            "일정 진행률을 수정하지 못했습니다"
        }
        val updatedJob = scheduleRepository.findJtsJobById(jobSeq)
            .orElseThrow { IllegalStateException("수정된 일정을 찾을 수 없습니다") }
        return toScheduleDto(updatedJob)
    }

    fun deleteSchedule(scheduleId: Long, currentUser: JtsUser) {
        val jobSeq = scheduleId.toString()
        val job = scheduleRepository.findJtsJobById(jobSeq)
            .orElseThrow { IllegalArgumentException("일정을 찾을 수 없습니다") }
        require(job.userSeq?.toLongOrNull() == currentUser.userSeq) { "권한이 없습니다" }
        deleteJobTree(jobSeq, currentUser)
    }

    fun resetDay(currentUser: JtsUser, date: String) {
        val selectedDate = LocalDate.parse(date)
        val userSeq = currentUser.userSeq.toString()
        scheduleRepository.findOwnedJobTemplates(userSeq)
            .filter { it.jobSeq != null && planMatchesDate(it, selectedDate) }
            .forEach { template ->
                scheduleRepository.insertAutoGenerationExclusion(
                    template.jobSeq!!,
                    userSeq,
                    date
                )
            }

        val displayedJobs = scheduleRepository.findJtsJobByUserAndDateRange(
            userSeq,
            date,
            date
        )
        displayedJobs
            .filter { it.userSeq == userSeq && it.upJobSeq == "0" }
            .distinctBy { it.jobSeq }
            .forEach { job ->
                val jobSeq = job.jobSeq
                    ?: throw IllegalStateException("JTS 일정 번호가 비어 있습니다")
                deleteJobTree(jobSeq, currentUser)
            }
    }

    private fun deleteJobTree(jobSeq: String, currentUser: JtsUser) {
        val childIds = scheduleRepository.findChildJtsJobIds(jobSeq)
        childIds.forEach { childJobSeq ->
            deleteJobTree(childJobSeq, currentUser)
        }

        val chatJobSeq = jobSeq.toLongOrNull()
            ?: throw IllegalStateException("JTS 일정 번호가 올바르지 않습니다")
        chatMessageRepository.deleteByJobSeq(chatJobSeq)
        chatRoomRepository.deleteByJobSeq(chatJobSeq)
        scheduleRepository.deleteScheduleTodosByJob(jobSeq)
        scheduleRepository.deleteJtsJobMembers(jobSeq)
        check(scheduleRepository.deleteJtsJob(jobSeq, currentUser.userSeq.toString()) == 1) {
            "일정을 삭제하지 못했습니다"
        }
    }

}
