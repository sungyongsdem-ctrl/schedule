package com.schedule.app.controller

import com.schedule.app.domain.JtsUser
import com.schedule.app.dto.*
import com.schedule.app.service.ScheduleService
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@RestController
@RequestMapping("/api/schedules")
class ScheduleController(private val scheduleService: ScheduleService) {

    @GetMapping
    fun getSchedules(
        @AuthenticationPrincipal user: JtsUser,
        @RequestParam startDate: String?,
        @RequestParam endDate: String?
    ): ResponseEntity<List<ScheduleDto>> {
        val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val today = LocalDate.now().format(fmt)
        return ResponseEntity.ok(scheduleService.getSchedules(user, startDate ?: today, endDate ?: today))
    }

    @PostMapping
    fun createSchedule(@AuthenticationPrincipal user: JtsUser, @RequestBody req: ScheduleRequest): ResponseEntity<ScheduleDto> =
        ResponseEntity.ok(scheduleService.createSchedule(user, req))

    @GetMapping("/{id}")
    fun getSchedule(@AuthenticationPrincipal user: JtsUser, @PathVariable id: Long): ResponseEntity<ScheduleDto> =
        ResponseEntity.ok(scheduleService.getSchedule(id, user))

    @PutMapping("/{id}")
    fun updateSchedule(
        @AuthenticationPrincipal user: JtsUser,
        @PathVariable id: Long,
        @RequestBody req: ScheduleEditRequest
    ): ResponseEntity<ScheduleDto> =
        ResponseEntity.ok(scheduleService.updateSchedule(id, user, req))

    @PostMapping("/{id}/invite")
    fun invite(
        @AuthenticationPrincipal user: JtsUser,
        @PathVariable id: Long,
        @RequestBody req: InviteRequest,
        request: HttpServletRequest
    ): ResponseEntity<ScheduleDto> =
        ResponseEntity.ok(scheduleService.inviteUsers(id, user, req.userIds, request.remoteAddr))

    @PutMapping("/{id}/progress")
    fun updateProgress(@AuthenticationPrincipal user: JtsUser, @PathVariable id: Long, @RequestBody req: ProgressRequest): ResponseEntity<ScheduleDto> =
        ResponseEntity.ok(scheduleService.updateProgress(id, user, req.progress))

    @DeleteMapping("/{id}")
    fun deleteSchedule(@AuthenticationPrincipal user: JtsUser, @PathVariable id: Long): ResponseEntity<Void> {
        scheduleService.deleteSchedule(id, user)
        return ResponseEntity.noContent().build()
    }

    @DeleteMapping("/reset")
    fun resetDay(
        @AuthenticationPrincipal user: JtsUser,
        @RequestParam date: String
    ): ResponseEntity<Void> {
        scheduleService.resetDay(user, date)
        return ResponseEntity.noContent().build()
    }
}
