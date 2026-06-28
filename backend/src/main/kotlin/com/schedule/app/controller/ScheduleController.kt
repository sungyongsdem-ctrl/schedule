package com.schedule.app.controller

import com.schedule.app.domain.User
import com.schedule.app.dto.*
import com.schedule.app.service.ScheduleService
import org.springframework.format.annotation.DateTimeFormat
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
        @AuthenticationPrincipal user: User,
        @RequestParam startDate: String?,
        @RequestParam endDate: String?
    ): ResponseEntity<List<ScheduleDto>> {
        val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val today = LocalDate.now().format(fmt)
        return ResponseEntity.ok(scheduleService.getSchedules(user, startDate ?: today, endDate ?: today))
    }

    @PostMapping
    fun createSchedule(@AuthenticationPrincipal user: User, @RequestBody req: ScheduleRequest): ResponseEntity<ScheduleDto> =
        ResponseEntity.ok(scheduleService.createSchedule(user, req))

    @GetMapping("/{id}")
    fun getSchedule(@AuthenticationPrincipal user: User, @PathVariable id: Long): ResponseEntity<ScheduleDto> {
        val schedules = scheduleService.getSchedules(user, "2000-01-01", "2099-12-31")
        return ResponseEntity.ok(schedules.first { it.id == id })
    }

    @PostMapping("/{id}/invite")
    fun invite(@AuthenticationPrincipal user: User, @PathVariable id: Long, @RequestBody req: InviteRequest): ResponseEntity<ScheduleDto> =
        ResponseEntity.ok(scheduleService.inviteUsers(id, user, req.userIds))

    @PutMapping("/{id}/progress")
    fun updateProgress(@AuthenticationPrincipal user: User, @PathVariable id: Long, @RequestBody req: ProgressRequest): ResponseEntity<ScheduleDto> =
        ResponseEntity.ok(scheduleService.updateProgress(id, user, req.progress))

    @DeleteMapping("/{id}")
    fun deleteSchedule(@AuthenticationPrincipal user: User, @PathVariable id: Long): ResponseEntity<Void> {
        scheduleService.deleteSchedule(id, user)
        return ResponseEntity.noContent().build()
    }
}
