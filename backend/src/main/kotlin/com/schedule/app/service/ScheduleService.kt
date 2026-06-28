package com.schedule.app.service

import com.schedule.app.domain.ChatRoom
import com.schedule.app.domain.Schedule
import com.schedule.app.domain.User
import com.schedule.app.dto.*
import com.schedule.app.repository.*
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional
class ScheduleService(
    private val scheduleRepository: ScheduleRepository,
    private val userRepository: UserRepository,
    private val chatRoomRepository: ChatRoomRepository
) {
    fun getSchedules(user: User, startDate: String, endDate: String): List<ScheduleDto> =
        scheduleRepository.findByParticipantAndDateRange(user.id, startDate, endDate).map { ScheduleDto.from(it) }

    fun createSchedule(user: User, req: ScheduleRequest): ScheduleDto {
        val schedule = Schedule(
            title = req.title, description = req.description, type = req.type,
            startDate = req.startDate, endDate = req.endDate, startTime = req.startTime, endTime = req.endTime,
            recurringType = req.recurringType, recurringEndDate = req.recurringEndDate,
            location = req.location, color = req.color, createdBy = user
        )
        schedule.participants.add(user)

        val invitedUsers = if (req.invitedUserIds.isNotEmpty())
            userRepository.findAllById(req.invitedUserIds) else emptyList()
        schedule.participants.addAll(invitedUsers)

        val saved = scheduleRepository.save(schedule)
        if (saved.participants.size >= 2) createChatRoom(saved)
        return ScheduleDto.from(scheduleRepository.findById(saved.id).get())
    }

    fun inviteUsers(scheduleId: Long, currentUser: User, userIds: List<Long>): ScheduleDto {
        val schedule = scheduleRepository.findById(scheduleId).orElseThrow { IllegalArgumentException("일정을 찾을 수 없습니다") }
        if (schedule.createdBy.id != currentUser.id) error("권한이 없습니다")
        val users = userRepository.findAllById(userIds)
        schedule.participants.addAll(users)
        if (schedule.participants.size >= 2 && schedule.chatRoom == null) createChatRoom(schedule)
        schedule.updatedAt = LocalDateTime.now()
        return ScheduleDto.from(scheduleRepository.save(schedule))
    }

    fun updateProgress(scheduleId: Long, currentUser: User, progress: Int): ScheduleDto {
        val schedule = scheduleRepository.findById(scheduleId).orElseThrow { IllegalArgumentException("일정을 찾을 수 없습니다") }
        if (!schedule.participants.any { it.id == currentUser.id }) error("참여자만 수정할 수 있습니다")
        schedule.progress = progress.coerceIn(0, 100)
        schedule.updatedAt = LocalDateTime.now()
        return ScheduleDto.from(scheduleRepository.save(schedule))
    }

    fun deleteSchedule(scheduleId: Long, currentUser: User) {
        val schedule = scheduleRepository.findById(scheduleId).orElseThrow { IllegalArgumentException("일정을 찾을 수 없습니다") }
        if (schedule.createdBy.id != currentUser.id) error("권한이 없습니다")
        scheduleRepository.delete(schedule)
    }

    private fun createChatRoom(schedule: Schedule) {
        val room = chatRoomRepository.save(ChatRoom(schedule = schedule))
        schedule.chatRoom = room
    }
}
