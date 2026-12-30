package com.grandcelebration.newyear2027.time

import com.grandcelebration.newyear2027.model.CelebrationPhase
import com.grandcelebration.newyear2027.model.CountdownSnapshot
import com.grandcelebration.newyear2027.model.DateSnapshot
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.TextStyle
import java.util.Locale

/**
 * Pure, deterministic calculator for the New Year 2027 countdown.
 * Target is strictly January 1, 2027 – 00:00:00 in the active timezone.
 */
object CountdownCalculator {

    val TARGET_DATE: LocalDate = LocalDate.of(2027, 1, 1)
    val TARGET_TIME: LocalTime = LocalTime.MIDNIGHT

    fun targetDateTime(zoneId: ZoneId): ZonedDateTime =
        ZonedDateTime.of(TARGET_DATE, TARGET_TIME, zoneId)

    fun calculate(
        nowInstant: Instant,
        zoneId: ZoneId,
        locale: Locale = Locale.ENGLISH
    ): CountdownSnapshot {
        val now = ZonedDateTime.ofInstant(nowInstant, zoneId)
        val target = targetDateTime(zoneId)
        val duration = Duration.between(now.toInstant(), target.toInstant())
        val totalMillis = duration.toMillis()

        val hour24 = now.hour
        val hour12Raw = hour24 % 12
        val hour12 = if (hour12Raw == 0) 12 else hour12Raw
        val amPm = if (hour24 < 12) "AM" else "PM"
        val offsetId = now.offset.id.let { if (it == "Z") "UTC+00:00" else "UTC$it" }

        val dateSnapshot = DateSnapshot(
            dayOfWeekShort = now.dayOfWeek.getDisplayName(TextStyle.SHORT, locale).uppercase(locale),
            dayOfMonth = now.dayOfMonth,
            dayFormatted = now.dayOfMonth.toString().padStart(2, '0'),
            monthShort = now.month.getDisplayName(TextStyle.SHORT, locale).uppercase(locale),
            monthFull = now.month.getDisplayName(TextStyle.FULL, locale),
            year = now.year,
            hour24 = hour24,
            hour12Formatted = hour12.toString().padStart(2, '0'),
            minuteFormatted = now.minute.toString().padStart(2, '0'),
            secondFormatted = now.second.toString().padStart(2, '0'),
            amPm = amPm,
            timezoneId = zoneId.id,
            utcOffset = offsetId,
            epochSecond = now.toEpochSecond()
        )

        val arrived = totalMillis <= 0L
        val remainingMillisClamped = totalMillis.coerceAtLeast(0L)
        // Use ceiling to whole seconds while > 0? Wait: standard digital clocks show floor of remaining seconds
        // so at 23:59:59.200 it shows 00:00:00.800 remaining -> floor=0s vs ceil=1s.
        // At 23:59:59.000 exactly: totalMillis = 1000 -> 1s! At 23:59:59.500 -> 500ms -> ceil = 1s!
        // At 00:00:00.000 -> totalMillis = 0 -> 0s (arrived!).
        // Using (ms + 999) / 1000 ensures the final "1" holds for the full final second and never displays 0 before midnight!
        val remainingSeconds = if (arrived) {
            0L
        } else {
            (remainingMillisClamped + 999L) / 1000L
        }

        val elapsedSinceMidnight = if (arrived) {
            (-totalMillis) / 1000L
        } else {
            0L
        }

        val days = remainingSeconds / 86_400L
        val remAfterDays = remainingSeconds % 86_400L
        val hours = (remAfterDays / 3_600L).toInt()
        val remAfterHours = remAfterDays % 3_600L
        val minutes = (remAfterHours / 60L).toInt()
        val seconds = (remAfterHours % 60L).toInt()

        val phase = when {
            arrived && elapsedSinceMidnight < 300L -> CelebrationPhase.MIDNIGHT_FINALE
            arrived -> CelebrationPhase.CELEBRATION_CONTINUES
            remainingSeconds <= 10L -> CelebrationPhase.FINAL_TEN
            remainingSeconds <= 60L -> CelebrationPhase.FINAL_MINUTE
            remainingSeconds <= 3_600L -> CelebrationPhase.EXCITEMENT_BUILDUP
            else -> CelebrationPhase.AMBIENT_COUNTDOWN
        }

        return CountdownSnapshot(
            currentDate = dateSnapshot,
            days = days,
            hours = hours,
            minutes = minutes,
            seconds = seconds,
            totalSecondsRemaining = remainingSeconds,
            totalMillisRemaining = remainingMillisClamped,
            elapsedSinceMidnightSeconds = elapsedSinceMidnight,
            isNewYearArrived = arrived,
            phase = phase,
            targetDisplay = "1 January 2027 • 12:00 AM"
        )
    }

    /** Formats a shareable message with live countdown or New Year greeting. */
    fun formatShareText(snapshot: CountdownSnapshot): String {
        return if (snapshot.isNewYearArrived) {
            "Happy New Year 2027! The grand celebration has begun! Wishing you joy, peace, and an unforgettable 2027!"
        } else {
            "New Year Countdown 2027: ${snapshot.daysFormatted}d : ${snapshot.hoursFormatted}h : ${snapshot.minutesFormatted}m : ${snapshot.secondsFormatted}s left until 1 January 2027 (${snapshot.currentDate.timezoneId})!"
        }
    }

    /** Formats elapsed celebration duration like "00:04:12" or "2d 05:14:22". */
    fun formatElapsed(seconds: Long): String {
        val safe = seconds.coerceAtLeast(0L)
        val d = safe / 86_400L
        val h = (safe % 86_400L) / 3_600L
        val m = (safe % 3_600L) / 60L
        val s = safe % 60L
        return if (d > 0) {
            "${d}d ${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
        } else {
            "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
        }
    }
}
