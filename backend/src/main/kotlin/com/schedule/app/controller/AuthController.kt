package com.schedule.app.controller

import com.schedule.app.domain.User
import com.schedule.app.dto.*
import com.schedule.app.service.AuthService
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth")
class AuthController(private val authService: AuthService) {

    @PostMapping("/register")
    fun register(@RequestBody req: RegisterRequest): ResponseEntity<UserDto> =
        ResponseEntity.ok(authService.register(req))

    @PostMapping("/login")
    fun login(@RequestBody req: LoginRequest): ResponseEntity<LoginResponse> =
        ResponseEntity.ok(authService.login(req))

    @GetMapping("/me")
    fun getProfile(@AuthenticationPrincipal user: User): ResponseEntity<UserDto> =
        ResponseEntity.ok(UserDto.from(user))

    @PutMapping("/me")
    fun updateProfile(@AuthenticationPrincipal user: User, @RequestBody req: UpdateProfileRequest): ResponseEntity<UserDto> =
        ResponseEntity.ok(authService.updateProfile(user, req))

    @PutMapping("/password")
    fun changePassword(@AuthenticationPrincipal user: User, @RequestBody req: ChangePasswordRequest): ResponseEntity<Map<String, String>> {
        authService.changePassword(user, req)
        return ResponseEntity.ok(mapOf("message" to "비밀번호가 변경되었습니다"))
    }
}
