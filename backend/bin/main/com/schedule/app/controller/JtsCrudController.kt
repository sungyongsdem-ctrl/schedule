package com.schedule.app.controller

import com.schedule.app.domain.JtsUser
import com.schedule.app.service.JtsCrudService
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/jts/{resource}")
class JtsCrudController(private val jtsCrudService: JtsCrudService) {

    @GetMapping
    fun list(
        @PathVariable resource: String,
        @AuthenticationPrincipal user: JtsUser
    ): ResponseEntity<List<Map<String, Any?>>> =
        ResponseEntity.ok(jtsCrudService.list(resource, user))

    @GetMapping("/item")
    fun get(
        @PathVariable resource: String,
        @AuthenticationPrincipal user: JtsUser,
        @RequestParam(required = false) keys: Map<String, String>?
    ): ResponseEntity<Map<String, Any?>> =
        ResponseEntity.ok(jtsCrudService.get(resource, user, keys ?: emptyMap()))

    @PostMapping
    fun create(
        @PathVariable resource: String,
        @AuthenticationPrincipal user: JtsUser,
        @RequestBody values: Map<String, Any?>,
        request: HttpServletRequest
    ): ResponseEntity<Map<String, Any?>> =
        ResponseEntity.status(HttpStatus.CREATED)
            .body(jtsCrudService.create(resource, user, values, request.remoteAddr))

    @PatchMapping("/item")
    fun update(
        @PathVariable resource: String,
        @AuthenticationPrincipal user: JtsUser,
        @RequestParam(required = false) keys: Map<String, String>?,
        @RequestBody values: Map<String, Any?>,
        request: HttpServletRequest
    ): ResponseEntity<Map<String, Any?>> =
        ResponseEntity.ok(
            jtsCrudService.update(resource, user, keys ?: emptyMap(), values, request.remoteAddr)
        )

    @DeleteMapping("/item")
    fun delete(
        @PathVariable resource: String,
        @AuthenticationPrincipal user: JtsUser,
        @RequestParam(required = false) keys: Map<String, String>?
    ): ResponseEntity<Void> {
        jtsCrudService.delete(resource, user, keys ?: emptyMap())
        return ResponseEntity.noContent().build()
    }
}
