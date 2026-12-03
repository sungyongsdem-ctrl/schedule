package com.schedule.app.service

import com.schedule.app.domain.JtsJob
import com.schedule.app.domain.JtsJobTmplt
import com.schedule.app.domain.JtsUser
import com.schedule.app.domain.ScheduleType
import com.schedule.app.repository.ChatMessageRepository
import com.schedule.app.repository.ChatRoomRepository
import com.schedule.app.repository.FriendRepository
import com.schedule.app.repository.ScheduleRepository
import com.schedule.app.repository.UserRepository
import com.schedule.app.dto.ScheduleRequest
import com.schedule.app.dto.ScheduleEditRequest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import java.util.Optional

class ScheduleServiceTest {
    @Test
    fun `only the schedule owner can edit it`() {
        val scheduleRepository = Mockito.mock(ScheduleRepository::class.java)
        val collaborator = JtsUser(userSeq = 2, userId = "collaborator", userNm = "Collaborator")
        val job = JtsJob(jobSeq = "31", userSeq = "1")
        Mockito.`when`(scheduleRepository.findJtsJobById("31")).thenReturn(Optional.of(job))
        val service = ScheduleService(
            scheduleRepository,
            Mockito.mock(UserRepository::class.java),
            Mockito.mock(FriendRepository::class.java),
            Mockito.mock(ChatRoomRepository::class.java),
            Mockito.mock(ChatMessageRepository::class.java),
            ScheduleTimeZoneResolver()
        )

        assertThrows(IllegalArgumentException::class.java) {
            service.updateSchedule(
                31L,
                collaborator,
                ScheduleEditRequest(
                    title = "Unauthorized edit",
                    description = null,
                    startTime = "15:30",
                    endTime = "16:15",
                    timeZone = "Asia/Seoul"
                )
            )
        }
        Mockito.verify(scheduleRepository).findJtsJobById("31")
        Mockito.verifyNoMoreInteractions(scheduleRepository)
    }

    @Test
    fun `updates owner schedule title description and times without changing its dates`() {
        val scheduleRepository = Mockito.mock(ScheduleRepository::class.java)
        val userRepository = Mockito.mock(UserRepository::class.java)
        val chatRoomRepository = Mockito.mock(ChatRoomRepository::class.java)
        val owner = JtsUser(userSeq = 1, userId = "owner", userNm = "Owner")
        val job = JtsJob(
            jobSeq = "31",
            userSeq = "1",
            upJobSeq = "0",
            jobNm = "Before",
            jobDtl = "Old details",
            jobStDttm = "20261124100000",
            jobEndDttm = "20261124110000",
            sysRegDt = "20261124090000",
            sysUpdDt = "20261124090000"
        )
        Mockito.`when`(scheduleRepository.findJtsJobById("31")).thenReturn(Optional.of(job))
        Mockito.`when`(scheduleRepository.updateJtsJobDetails(job, "1")).thenReturn(1)
        Mockito.`when`(userRepository.findJtsUserBySeq(1L)).thenReturn(Optional.of(owner))
        Mockito.`when`(userRepository.findAllById(listOf(1L))).thenReturn(listOf(owner))
        Mockito.`when`(scheduleRepository.findJtsJobMemberUserIds("31")).thenReturn(emptyList())
        Mockito.`when`(chatRoomRepository.findByJobSeq(31L)).thenReturn(Optional.empty())

        val service = ScheduleService(
            scheduleRepository,
            userRepository,
            Mockito.mock(FriendRepository::class.java),
            chatRoomRepository,
            Mockito.mock(ChatMessageRepository::class.java),
            ScheduleTimeZoneResolver()
        )

        val updated = service.updateSchedule(
            31L,
            owner,
            ScheduleEditRequest(
                title = "After",
                description = "Updated details",
                startTime = "15:30",
                endTime = "16:15",
                timeZone = "Asia/Seoul"
            )
        )

        assertEquals("After", updated.title)
        assertEquals("Updated details", updated.description)
        assertEquals("2026-11-24", updated.startDate)
        assertEquals("2026-11-24", updated.endDate)
        assertEquals("15:30", updated.startTime)
        assertEquals("16:15", updated.endTime)
        assertEquals("20261124153000", job.jobStDttm)
        assertEquals("20261124161500", job.jobEndDttm)
        Mockito.verify(scheduleRepository).updateJtsJobDetails(job, "1")
    }

    @Test
    fun `creates child schedules from a selected plan and copies invitations`() {
        val scheduleRepository = Mockito.mock(ScheduleRepository::class.java)
        val userRepository = Mockito.mock(UserRepository::class.java)
        val chatRoomRepository = Mockito.mock(ChatRoomRepository::class.java)
        val owner = JtsUser(userSeq = 1, userId = "owner", userNm = "Owner")
        val invitee = JtsUser(userSeq = 2, userId = "invitee", userNm = "Invitee")
        val rootTemplate = JtsJobTmplt(
            jobSeq = "20",
            userSeq = "1",
            upJobSeq = "0",
            jobNm = "Plan",
            jobStDt = "20261101",
            jobEndDt = "20261130",
            jobStDttm = "20261101080000",
            jobEndDttm = "20261130180000"
        )
        val childTemplate = JtsJobTmplt(
            jobSeq = "21",
            userSeq = "1",
            upJobSeq = "20",
            jobNm = "Plan child",
            jobStDt = "20261103",
            jobEndDt = "20261104",
            jobStDttm = "20261103090030",
            jobEndDttm = "20261104100000",
            publicYn = "N",
            satInYn = "N",
            sunInYn = "Y",
            prgrsRto = "25"
        )
        val insertedJobs = mutableListOf<JtsJob>()

        Mockito.`when`(scheduleRepository.findOwnedTopLevelJobTemplateTree("20", "1"))
            .thenReturn(listOf(rootTemplate, childTemplate))
        Mockito.`when`(userRepository.findAllById(listOf(2L))).thenReturn(listOf(invitee))
        Mockito.`when`(userRepository.findAllById(listOf(1L, 2L))).thenReturn(listOf(owner, invitee))
        Mockito.`when`(userRepository.findJtsUserBySeq(1L)).thenReturn(Optional.of(owner))
        Mockito.`when`(scheduleRepository.findJtsJobMemberUserIds("101")).thenReturn(listOf(2L))
        Mockito.`when`(scheduleRepository.findJtsJobById("101"))
            .thenAnswer { Optional.of(insertedJobs.first()) }
        Mockito.`when`(chatRoomRepository.findByJobSeq(101L)).thenReturn(Optional.empty())
        Mockito.doAnswer { invocation ->
            val job = invocation.getArgument<JtsJob>(0)
            job.jobSeq = (101 + insertedJobs.size).toString()
            insertedJobs.add(job)
            1
        }.`when`(scheduleRepository).insertJtsJob(Mockito.any(JtsJob::class.java) ?: JtsJob())

        val service = ScheduleService(
            scheduleRepository,
            userRepository,
            Mockito.mock(FriendRepository::class.java),
            chatRoomRepository,
            Mockito.mock(ChatMessageRepository::class.java),
            ScheduleTimeZoneResolver()
        )
        val request = ScheduleRequest(
            title = "Schedule",
            description = null,
            type = ScheduleType.PERIOD,
            startDate = "2026-11-18",
            endDate = "2026-11-20",
            startTime = "09:00",
            endTime = "18:00",
            timeZone = "Asia/Seoul",
            recurringType = null,
            recurringEndDate = null,
            location = null,
            color = null,
            invitedUserIds = listOf(2L),
            templateJobSeq = "20"
        )

        service.createSchedule(owner, request)

        assertEquals(2, insertedJobs.size)
        assertEquals("Schedule", insertedJobs[0].jobNm)
        assertEquals("20", insertedJobs[0].tmpltJobSeq)
        assertEquals("0", insertedJobs[0].upJobSeq)
        assertEquals("Plan child", insertedJobs[1].jobNm)
        assertEquals("21", insertedJobs[1].tmpltJobSeq)
        assertEquals("101", insertedJobs[1].upJobSeq)
        assertEquals("20261103090030", insertedJobs[1].jobStDttm)
        assertEquals("2026-11-03T00:00:30", insertedJobs[1].jobStSdTstp.toString())
        assertEquals("25", insertedJobs[1].prgrsRto)
        Mockito.verify(scheduleRepository).insertJtsJobMember("101", "2", "1", "127.0.0.1")
        Mockito.verify(scheduleRepository).insertJtsJobMember("102", "2", "1", "127.0.0.1")
    }
}
