package com.schedule.app.service

import com.ibm.icu.util.TimeZone as IcuTimeZone
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Locale

@Component
class ScheduleTimeZoneResolver {
    fun resolve(timeZoneId: String): ResolvedScheduleTimeZone {
        require(timeZoneId in ZoneId.getAvailableZoneIds()) {
            "올바른 시간대가 아닙니다"
        }

        val zoneId = ZoneId.of(timeZoneId)
        // ICU CLDR data identifies the primary country for each IANA time zone.
        val alpha2Code = IcuTimeZone.getRegion(zoneId.id)
        require(alpha2Code.matches(Regex("[A-Z]{2}")) && alpha2Code in Locale.getISOCountries()) {
            "시간대에서 국가 코드를 확인할 수 없습니다"
        }

        val alpha3Code = Locale.forLanguageTag("und-$alpha2Code").getISO3Country()
        require(alpha3Code.matches(Regex("[A-Z]{3}"))) {
            "시간대에서 국가 코드를 확인할 수 없습니다"
        }

        return ResolvedScheduleTimeZone(zoneId, alpha3Code)
    }
}

data class ResolvedScheduleTimeZone(
    val zoneId: ZoneId,
    val countryCode: String
) {
    fun toUtc(date: String, time: String?): LocalDateTime {
        val localDateTime = LocalDate.parse(date).atTime(
            time?.takeIf { it.isNotBlank() }?.let(LocalTime::parse) ?: LocalTime.MIDNIGHT
        )
        return localDateTime.atZone(zoneId)
            .withZoneSameInstant(ZoneOffset.UTC)
            .toLocalDateTime()
    }
}
