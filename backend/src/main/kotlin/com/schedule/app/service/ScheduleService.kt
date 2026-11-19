package com.schedule.app.service

import com.schedule.app.domain.*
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
    fun getSchedules(user: JtsUser, startDate: String, endDate: String): List<ScheduleDto> =
        scheduleRepository.findJtsJobByUserAndDateRange(user.userSeq.toString(), startDate, endDate)
            .map(::toScheduleDto)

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
            description = null,
            type = ScheduleType.DAILY,
            startDate = startDate,
            endDate = endDate,
            startTime = toIsoTime(job.jobStDttm),
            endTime = toIsoTime(job.jobEndDttm),
            recurringType = null,
            recurringEndDate = null,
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
        val job = JtsJob(
            userSeq = user.userSeq.toString(),
            upJobSeq = "0",
            tmpltJobSeq = templateJobSeq,
            jobNm = req.title,
            jobStDttm = toJtsDateTime(req.startDate, req.startTime),
            jobEndDttm = toJtsDateTime(endDate, req.endTime),
            jobStSdTstp = scheduleTimeZone.toUtc(req.startDate, req.startTime),
            jobEndSdTstp = scheduleTimeZone.toUtc(endDate, req.endTime),
            publicYn = "Y",
            satInYn = "N",
            sunInYn = "N",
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
        val chatJobSeq = job.jobSeq?.toLongOrNull()
            ?: throw IllegalStateException("JTS 일정 번호가 올바르지 않습니다")
        chatMessageRepository.deleteByJobSeq(chatJobSeq)
        chatRoomRepository.deleteByJobSeq(chatJobSeq)
        scheduleRepository.deleteJtsJobMembers(jobSeq)
        check(scheduleRepository.deleteJtsJob(jobSeq, currentUser.userSeq.toString()) == 1) {
            "일정을 삭제하지 못했습니다"
        }
    }

}
