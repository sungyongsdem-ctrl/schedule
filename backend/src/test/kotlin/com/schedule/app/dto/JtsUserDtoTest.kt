package com.schedule.app.dto

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.schedule.app.domain.JtsUser
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

class JtsUserDtoTest {
    @Test
    fun `serializes frontend user aliases`() {
        val dto = JtsUserDto.from(
            JtsUser(
                userSeq = 42,
                userId = "jts-user",
                userNm = "Schedule User",
                sysRegDt = LocalDateTime.parse("2026-11-16T20:00:00"),
                sysUpdDt = LocalDateTime.parse("2026-11-16T20:00:00")
            )
        )

        val mapper = jacksonObjectMapper().findAndRegisterModules()
        val json = mapper.readTree(mapper.writeValueAsString(dto))

        assertEquals(42, json["id"].asInt())
        assertEquals("Schedule User", json["name"].asText())
    }
}
