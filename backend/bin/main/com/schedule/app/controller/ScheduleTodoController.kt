package com.schedule.app.controller

import com.schedule.app.domain.JtsUser
import com.schedule.app.dto.AddScheduleTodoRequest
import com.schedule.app.dto.ScheduleTodoDto
import com.schedule.app.dto.UpdateScheduleTodoRequest
import com.schedule.app.service.ScheduleTodoService
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/schedules/{scheduleId}/todos")
class ScheduleTodoController(private val scheduleTodoService: ScheduleTodoService) {

    @GetMapping
    fun list(
        @PathVariable scheduleId: Long,
        @AuthenticationPrincipal user: JtsUser
    ): ResponseEntity<List<ScheduleTodoDto>> =
        ResponseEntity.ok(scheduleTodoService.list(scheduleId, user))

    @PostMapping
    fun add(
        @PathVariable scheduleId: Long,
        @AuthenticationPrincipal user: JtsUser,
        @RequestBody request: AddScheduleTodoRequest,
        servletRequest: HttpServletRequest
    ): ResponseEntity<List<ScheduleTodoDto>> =
        ResponseEntity.status(HttpStatus.CREATED)
            .body(scheduleTodoService.add(scheduleId, user, request, servletRequest.remoteAddr))

    @PatchMapping("/{todoJobSeq}")
    fun updateCompletion(
        @PathVariable scheduleId: Long,
        @PathVariable todoJobSeq: String,
        @AuthenticationPrincipal user: JtsUser,
        @RequestBody request: UpdateScheduleTodoRequest,
        servletRequest: HttpServletRequest
    ): ResponseEntity<Void> {
        scheduleTodoService.updateCompletion(
            scheduleId,
            user,
            todoJobSeq,
            request,
            servletRequest.remoteAddr
        )
        return ResponseEntity.noContent().build()
    }

    @DeleteMapping("/{todoJobSeq}")
    fun delete(
        @PathVariable scheduleId: Long,
        @PathVariable todoJobSeq: String,
        @AuthenticationPrincipal user: JtsUser
    ): ResponseEntity<Void> {
        scheduleTodoService.delete(scheduleId, user, todoJobSeq)
        return ResponseEntity.noContent().build()
    }
}
