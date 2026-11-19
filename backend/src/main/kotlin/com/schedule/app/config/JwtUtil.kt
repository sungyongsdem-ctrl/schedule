package com.schedule.app.config

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.nio.charset.StandardCharsets
import java.util.Date

@Component
class JwtUtil(
    @Value("\${jwt.secret}") private val secret: String,
    @Value("\${jwt.expiration}") private val expiration: Long
) {
    private val key by lazy { Keys.hmacShaKeyFor(secret.toByteArray(StandardCharsets.UTF_8)) }

    fun generateToken(userSeq: Long, phone: String): String =
        Jwts.builder()
            .subject(phone)
            .claim("userSeq", userSeq)
            .issuedAt(Date())
            .expiration(Date(System.currentTimeMillis() + expiration))
            .signWith(key)
            .compact()

    fun validateToken(token: String): Boolean = runCatching { getClaims(token); true }.getOrDefault(false)

    fun getPhone(token: String): String = getClaims(token).subject

    fun getUserSeq(token: String): Long? =
        getClaims(token)["userSeq"]?.toString()?.toLongOrNull()?.takeIf { it > 0 }

    private fun getClaims(token: String): Claims =
        Jwts.parser().verifyWith(key).build().parseSignedClaims(token).payload
}
