package com.schedule.app.service

import com.schedule.app.config.JwtUtil
import com.schedule.app.domain.JtsUser
import com.schedule.app.dto.*
import com.schedule.app.repository.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random

@Service
@Transactional
class AuthService(
    private val repository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtUtil: JwtUtil,
    private val mailSender: JavaMailSender
) {
    private data class EmailVerification(
        val code: String,
        val expiresAt: LocalDateTime,
        var verifiedToken: String? = null
    )

    private val emailVerifications = ConcurrentHashMap<String, EmailVerification>()

    fun isUserIdAvailable(userId: String): Boolean {
        require(userId.isNotBlank() && userId.length <= 20) { "아이디는 1~20자로 입력하세요" }
        return !repository.existsJtsUserId(userId)
    }

    fun sendEmailCode(email: String): String {
        val normalizedEmail = email.trim().lowercase()
        require(normalizedEmail.matches(Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))) {
            "올바른 이메일 주소를 입력하세요"
        }
        val code = Random.nextInt(100000, 1000000).toString()
        emailVerifications[normalizedEmail] = EmailVerification(
            code = code,
            expiresAt = LocalDateTime.now().plusMinutes(10)
        )
        val message = SimpleMailMessage().apply {
            setTo(normalizedEmail)
            subject = "[Schedule] 회원가입 이메일 인증번호"
            text = "회원가입 인증번호는 $code 입니다.\n10분 이내에 입력해 주세요."
        }
        mailSender.send(message)
        return "인증번호를 이메일로 보냈습니다"
    }

    fun verifyEmailCode(email: String, code: String): String {
        val normalizedEmail = email.trim().lowercase()
        val verification = emailVerifications[normalizedEmail]
            ?: throw IllegalArgumentException("인증번호를 먼저 요청하세요")
        if (LocalDateTime.now().isAfter(verification.expiresAt)) {
            emailVerifications.remove(normalizedEmail)
            throw IllegalArgumentException("인증번호가 만료되었습니다")
        }
        if (verification.code != code.trim()) {
            throw IllegalArgumentException("인증번호가 일치하지 않습니다")
        }
        val token = UUID.randomUUID().toString()
        verification.verifiedToken = token
        return token
    }

    fun register(req: RegisterRequest): JtsUserDto {
        require(req.userId.isNotBlank() && req.userId.length <= 20) { "아이디는 1~20자로 입력하세요" }
        require(req.userNm.isNotBlank() && req.userNm.length <= 100) { "이름은 1~100자로 입력하세요" }
        require(req.userSeCd in setOf("01", "02")) { "사용자 구분을 선택하세요" }
        require(req.password.length >= 6) { "비밀번호는 6자 이상이어야 합니다" }
        require(req.password.toByteArray(Charsets.UTF_8).size <= 72) { "비밀번호는 UTF-8 기준 72바이트 이하여야 합니다" }
        val email = req.email?.trim()?.lowercase().orEmpty()
        require(email.isNotBlank() && email.length <= 100) { "이메일을 입력하세요" }
        require(email.matches(Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))) {
            "올바른 이메일 주소를 입력하세요"
        }
        val verificationToken = req.emailVerificationToken?.trim().orEmpty()
        require(verificationToken.isNotBlank()) { "이메일 인증을 완료하세요" }
        val verification = emailVerifications[email]
        require(verification != null && verification.verifiedToken == verificationToken) {
            "이메일 인증이 올바르지 않습니다"
        }
        require(LocalDateTime.now().isBefore(verification.expiresAt)) {
            "이메일 인증이 만료되었습니다"
        }
        if (repository.existsJtsUserId(req.userId)) error("이미 사용 중인 아이디입니다")
        val user = JtsUser(
            userNm = req.userNm,
            mblTnenc = "JTS${UUID.randomUUID().toString().replace("-", "").take(17)}",
            userPwd = passwordEncoder.encode(req.password),
            userId = req.userId,
            userSeCd = req.userSeCd,
            emenc = email
        )
        check(repository.insertJtsUser(user) == 1) { "JTS 회원정보를 저장하지 못했습니다" }
        emailVerifications.remove(email)
        return JtsUserDto.from(user.copy(mblTnenc = ""))
    }

    fun login(req: LoginRequest): LoginResponse {
        val credentials = repository.findJtsCredentialsByUserId(req.userId)
        val jtsCredentials = when (credentials.size) {
            0 -> throw IllegalArgumentException("존재하지 않는 계정입니다")
            1 -> credentials.single()
            else -> throw IllegalArgumentException("중복된 JTS 아이디입니다")
        }
        if (!passwordEncoder.matches(req.password, jtsCredentials.password)) {
            throw IllegalArgumentException("비밀번호가 일치하지 않습니다")
        }
        val userSeq = jtsCredentials.userSeq.toLongOrNull()
            ?: throw IllegalStateException("JTS_USER의 USER_SEQ가 유효한 숫자가 아닙니다")
        val user = repository.findById(userSeq)
            .orElseThrow { IllegalArgumentException("존재하지 않는 계정입니다") }
        return LoginResponse(jwtUtil.generateToken(user.userSeq, user.mblTnenc), JtsUserDto.from(user))
    }

    fun changePassword(user: JtsUser, req: ChangePasswordRequest) {
        val credentials = repository.findJtsCredentialsByUserSeq(user.userSeq.toString())
        val jtsCredentials = when (credentials.size) {
            0 -> null
            1 -> credentials.single()
            else -> throw IllegalStateException("중복된 JTS 사용자 번호입니다")
        }
        val currentPassword = jtsCredentials?.password ?: user.userPwd
        if (!passwordEncoder.matches(req.currentPassword, currentPassword)) {
            throw IllegalArgumentException("현재 비밀번호가 일치하지 않습니다")
        }
        val encodedPassword = passwordEncoder.encode(req.newPassword)
        check(repository.updateJtsPassword(user.userSeq.toString(), encodedPassword) == 1) {
            "JTS_USER 비밀번호를 변경하지 못했습니다"
        }
    }

    fun updateProfile(user: JtsUser, req: UpdateProfileRequest): JtsUserDto {
        req.name?.let { require(it.isNotBlank()) { "이름을 입력하세요" } }
        req.name?.let { user.userNm = it }
        req.phone?.let { user.mblTnenc = it }
        req.email?.let { user.emenc = it }
        req.birthDate?.let { user.brdt = it.replace("-", "") }
        req.address?.let { user.homeAddr = it }
        req.addressDetail?.let { user.homeAddrDtl = it }
        req.zip?.let { user.zip = it }
        req.name?.let { require(it.length <= 100) { "이름은 100자 이하여야 합니다" } }
        req.phone?.let { require(it.length <= 50) { "핸드폰번호는 50자 이하여야 합니다" } }
        req.email?.let { require(it.length <= 100) { "이메일은 100자 이하여야 합니다" } }
        user.brdt.let { birthDate ->
            require(birthDate.isEmpty() || birthDate.matches(Regex("\\d{8}"))) {
                "생년월일은 YYYYMMDD 형식으로 입력하세요"
            }
        }
        req.address?.let { require(it.length <= 500) { "주소는 500자 이하여야 합니다" } }
        req.addressDetail?.let { require(it.length <= 100) { "상세주소는 100자 이하여야 합니다" } }
        req.zip?.let { require(it.length <= 6) { "우편번호는 6자 이하여야 합니다" } }
        user.sysUpdDt = LocalDateTime.now()
        check(repository.updateJtsProfile(user) == 1) {
            "JTS 회원정보를 수정하지 못했습니다"
        }
        return JtsUserDto.from(user)
    }
}
