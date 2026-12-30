package com.grandcelebration.newyear2027

import com.grandcelebration.newyear2027.model.CelebrationPhase
import com.grandcelebration.newyear2027.time.CountdownCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class CountdownCalculatorTest {

    @Test
    fun dec30ToDec31_rollsDateAccurately() {
        val zone = ZoneId.of("Asia/Kolkata")
        val dec30 = ZonedDateTime.of(2026, 12, 30, 23, 59, 59, 0, zone).toInstant()
        val dec31 = ZonedDateTime.of(2026, 12, 31, 0, 0, 0, 0, zone).toInstant()

        val snap30 = CountdownCalculator.calculate(dec30, zone)
        val snap31 = CountdownCalculator.calculate(dec31, zone)

        assertEquals("WED", snap30.currentDate.dayOfWeekShort)
        assertEquals("30", snap30.currentDate.dayFormatted)
        assertEquals("DEC", snap30.currentDate.monthShort)
        assertEquals(2026, snap30.currentDate.year)
        assertEquals(1L, snap30.days)
        assertEquals(0, snap30.hours)
        assertEquals(0, snap30.minutes)
        assertEquals(1, snap30.seconds)

        assertEquals("THU", snap31.currentDate.dayOfWeekShort)
        assertEquals("31", snap31.currentDate.dayFormatted)
        assertEquals("DEC", snap31.currentDate.monthShort)
        assertEquals(2026, snap31.currentDate.year)
        assertEquals(1L, snap31.days)
        assertEquals(0, snap31.hours)
        assertEquals(0, snap31.minutes)
        assertEquals(0, snap31.seconds)
        assertFalse(snap31.isNewYearArrived)
    }

    @Test
    fun dec31ToJan1_exactMidnightTransition() {
        val zone = ZoneId.of("UTC")
        val oneSecBefore = ZonedDateTime.of(2026, 12, 31, 23, 59, 59, 0, zone).toInstant()
        val halfSecBefore = ZonedDateTime.of(2026, 12, 31, 23, 59, 59, 500_000_000, zone).toInstant()
        val exactMidnight = ZonedDateTime.of(2027, 1, 1, 0, 0, 0, 0, zone).toInstant()

        val sBefore = CountdownCalculator.calculate(oneSecBefore, zone)
        assertFalse(sBefore.isNewYearArrived)
        assertEquals(1L, sBefore.totalSecondsRemaining)
        assertEquals(CelebrationPhase.FINAL_TEN, sBefore.phase)
        assertEquals("31", sBefore.currentDate.dayFormatted)
        assertEquals("DEC", sBefore.currentDate.monthShort)
        assertEquals(2026, sBefore.currentDate.year)

        // Half a second before midnight still holds "1" and has not arrived yet
        val sHalf = CountdownCalculator.calculate(halfSecBefore, zone)
        assertFalse(sHalf.isNewYearArrived)
        assertEquals(1L, sHalf.totalSecondsRemaining)

        // Exact midnight rolls to FRI 01 JAN 2027 and triggers MIDNIGHT_FINALE
        val sMidnight = CountdownCalculator.calculate(exactMidnight, zone)
        assertTrue(sMidnight.isNewYearArrived)
        assertEquals(0L, sMidnight.totalSecondsRemaining)
        assertEquals(CelebrationPhase.MIDNIGHT_FINALE, sMidnight.phase)
        assertEquals("FRI", sMidnight.currentDate.dayOfWeekShort)
        assertEquals("01", sMidnight.currentDate.dayFormatted)
        assertEquals("JAN", sMidnight.currentDate.monthShort)
        assertEquals(2027, sMidnight.currentDate.year)
    }

    @Test
    fun timelinePhases_progressSmoothly() {
        val zone = ZoneId.of("UTC")
        val twoHoursOut = ZonedDateTime.of(2026, 12, 31, 22, 0, 0, 0, zone).toInstant()
        val thirtyMinOut = ZonedDateTime.of(2026, 12, 31, 23, 30, 0, 0, zone).toInstant()
        val fortyFiveSecOut = ZonedDateTime.of(2026, 12, 31, 23, 59, 15, 0, zone).toInstant()
        val fiveSecOut = ZonedDateTime.of(2026, 12, 31, 23, 59, 55, 0, zone).toInstant()
        val tenMinAfter = ZonedDateTime.of(2027, 1, 1, 0, 10, 0, 0, zone).toInstant()

        assertEquals(CelebrationPhase.AMBIENT_COUNTDOWN, CountdownCalculator.calculate(twoHoursOut, zone).phase)
        assertEquals(CelebrationPhase.EXCITEMENT_BUILDUP, CountdownCalculator.calculate(thirtyMinOut, zone).phase)
        assertEquals(CelebrationPhase.FINAL_MINUTE, CountdownCalculator.calculate(fortyFiveSecOut, zone).phase)
        assertEquals(CelebrationPhase.FINAL_TEN, CountdownCalculator.calculate(fiveSecOut, zone).phase)
        assertEquals(CelebrationPhase.CELEBRATION_CONTINUES, CountdownCalculator.calculate(tenMinAfter, zone).phase)
    }

    @Test
    fun timezoneChange_updatesRemainingTimeAccurately() {
        // Same exact instant in UTC
        val instant = ZonedDateTime.of(2026, 12, 31, 19, 0, 0, 0, ZoneId.of("UTC")).toInstant()

        // In IST (UTC+5:30) it is already 00:30 AM on Jan 1, 2027!
        val istSnap = CountdownCalculator.calculate(instant, ZoneId.of("Asia/Kolkata"))
        assertTrue(istSnap.isNewYearArrived)
        assertEquals("01", istSnap.currentDate.dayFormatted)
        assertEquals(2027, istSnap.currentDate.year)

        // In UTC it is 19:00 on Dec 31 -> 5 hours left
        val utcSnap = CountdownCalculator.calculate(instant, ZoneId.of("UTC"))
        assertFalse(utcSnap.isNewYearArrived)
        assertEquals(5, utcSnap.hours)
        assertEquals("31", utcSnap.currentDate.dayFormatted)

        // In New York (UTC-5 in winter) it is 14:00 on Dec 31 -> 10 hours left
        val nySnap = CountdownCalculator.calculate(instant, ZoneId.of("America/New_York"))
        assertFalse(nySnap.isNewYearArrived)
        assertEquals(10, nySnap.hours)
        assertEquals("31", nySnap.currentDate.dayFormatted)
    }

    @Test
    fun formattingHelpers_produceExpectedOutput() {
        assertEquals("00:04:12", CountdownCalculator.formatElapsed(252L))
        assertEquals("2d 05:00:09", CountdownCalculator.formatElapsed(2L * 86400L + 5L * 3600L + 9L))

        val zone = ZoneId.of("UTC")
        val snap = CountdownCalculator.calculate(
            ZonedDateTime.of(2027, 1, 1, 0, 0, 5, 0, zone).toInstant(), zone
        )
        assertTrue(CountdownCalculator.formatShareText(snap).contains("Happy New Year 2027"))
    }
}
