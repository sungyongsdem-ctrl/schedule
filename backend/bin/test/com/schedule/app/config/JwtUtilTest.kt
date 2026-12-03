package com.schedule.app.config

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class JwtUtilTest {
    private val secret = "aSecretKeyThatIsLongEnoughForHmacSha256!"
    private val jwtUtil = JwtUtil(secret, 60_000)
    private val signingKey = Keys.hmacShaKeyFor(secret.toByteArray(Charsets.UTF_8))

    @Test
    fun `missing user sequence is rejected`() {
        val token = Jwts.builder()
            .subject("old-token")
            .signWith(signingKey)
            .compact()

        assertNull(jwtUtil.getUserSeq(token))
    }

    @Test
    fun `non-numeric user sequence is rejected`() {
        val token = Jwts.builder()
            .claim("userSeq", "null")
            .signWith(signingKey)
            .compact()

        assertNull(jwtUtil.getUserSeq(token))
    }
}
