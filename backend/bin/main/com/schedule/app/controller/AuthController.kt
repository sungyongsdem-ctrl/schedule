package com.schedule.app.controller

import com.schedule.app.domain.JtsUser
import com.schedule.app.dto.*
import com.schedule.app.service.AuthService
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth")
class AuthController(private val authService: AuthService) {

    @GetMapping("/check-user-id")
    fun checkUserId(@RequestParam userId: String): ResponseEntity<Map<String, Boolean>> =
        ResponseEntity.ok(mapOf("available" to authService.isUserIdAvailable(userId)))

    @PostMapping("/email/send-code")
    fun sendEmailCode(@RequestBody req: SendEmailCodeRequest): ResponseEntity<Map<String, String>> =
        ResponseEntity.ok(mapOf("message" to authService.sendEmailCode(req.email)))

    @PostMapping("/email/verify-code")
    fun verifyEmailCode(@RequestBody req: VerifyEmailCodeRequest): ResponseEntity<Map<String, String>> =
        ResponseEntity.ok(mapOf("verificationToken" to authService.verifyEmailCode(req.email, req.code)))

    @PostMapping("/register")
    fun register(@RequestBody req: RegisterRequest): ResponseEntity<JtsUserDto> =
        ResponseEntity.ok(authService.register(req))

    @PostMapping("/login")
    fun login(@RequestBody req: LoginRequest): ResponseEntity<LoginResponse> {
        val response = authService.login(req)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/session")
    fun checkSession(@AuthenticationPrincipal user: JtsUser?): ResponseEntity<Map<String, Boolean>> =
        ResponseEntity.ok(mapOf("authenticated" to (user != null)))

    @GetMapping("/me")
    fun getProfile(@AuthenticationPrincipal user: JtsUser): ResponseEntity<JtsUserDto> =
        ResponseEntity.ok(JtsUserDto.from(user))

    @PutMapping("/me")
    fun updateProfile(@AuthenticationPrincipal user: JtsUser, @RequestBody req: UpdateProfileRequest): ResponseEntity<JtsUserDto> =
        ResponseEntity.ok(authService.updateProfile(user, req))

    @PutMapping("/password")
    fun changePassword(@AuthenticationPrincipal user: JtsUser, @RequestBody req: ChangePasswordRequest): ResponseEntity<Map<String, String>> {
        authService.changePassword(user, req)
        return ResponseEntity.ok(mapOf("message" to "비밀번호가 변경되었습니다"))
    }
}
