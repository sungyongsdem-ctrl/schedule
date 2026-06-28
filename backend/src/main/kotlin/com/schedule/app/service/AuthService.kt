package com.schedule.app.service

import com.schedule.app.config.JwtUtil
import com.schedule.app.domain.User
import com.schedule.app.dto.*
import com.schedule.app.repository.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtUtil: JwtUtil
) {
    fun register(req: RegisterRequest): UserDto {
        if (userRepository.existsByPhone(req.phone)) error("이미 사용 중인 전화번호입니다")
        val user = userRepository.save(User(
            name = req.name, phone = req.phone,
            password = passwordEncoder.encode(req.password),
            email = req.email
        ))
        return UserDto.from(user)
    }

    fun login(req: LoginRequest): LoginResponse {
        val user = userRepository.findByPhone(req.phone).orElseThrow { IllegalArgumentException("존재하지 않는 계정입니다") }
        if (!passwordEncoder.matches(req.password, user.password)) error("비밀번호가 일치하지 않습니다")
        return LoginResponse(jwtUtil.generateToken(user.id, user.phone), UserDto.from(user))
    }

    fun changePassword(user: User, req: ChangePasswordRequest) {
        if (!passwordEncoder.matches(req.currentPassword, user.password)) error("현재 비밀번호가 일치하지 않습니다")
        user.password = passwordEncoder.encode(req.newPassword)
        userRepository.save(user)
    }

    fun updateProfile(user: User, req: UpdateProfileRequest): UserDto {
        req.name?.let { user.name = it }
        req.email?.let { user.email = it }
        req.birthDate?.let { user.birthDate = it }
        req.address?.let { user.address = it }
        user.updatedAt = LocalDateTime.now()
        return UserDto.from(userRepository.save(user))
    }
}
