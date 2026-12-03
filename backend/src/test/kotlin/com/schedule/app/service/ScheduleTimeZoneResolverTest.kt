package com.schedule.app.service

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

class ScheduleTimeZoneResolverTest {
    private val resolver = ScheduleTimeZoneResolver()

    @Test
    fun `maps Seoul time zone to Korea alpha-3 code and UTC timestamp`() {
        val timeZone = resolver.resolve("Asia/Seoul")

        assertEquals("KOR", timeZone.countryCode)
        assertEquals(
            LocalDateTime.parse("2026-11-18T00:00:00"),
            timeZone.toUtc("2026-11-18", "09:00")
        )
        assertEquals(
            LocalDateTime.parse("2026-11-17T15:30:00"),
            timeZone.toUtc("2026-11-18", "00:30")
        )
    }

    @Test
    fun `converts daylight saving time using the selected zone rules`() {
        val timeZone = resolver.resolve("America/New_York")

        assertEquals("USA", timeZone.countryCode)
        assertEquals(
            LocalDateTime.parse("2026-07-15T13:00:00"),
            timeZone.toUtc("2026-07-15", "09:00")
        )
    }

    @Test
    fun `rejects invalid time zones and zones without a specific country`() {
        assertThrows(IllegalArgumentException::class.java) { resolver.resolve("Not/AZone") }
        assertThrows(IllegalArgumentException::class.java) { resolver.resolve("UTC") }
    }
}
