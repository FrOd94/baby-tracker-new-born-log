package com.example.babytracker.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class TimeFormattingTest {

    @Test
    fun formatElapsedSince_handlesNullSubMinuteHoursAndDays() {
        val now = 100L * 86_400_000L
        assertEquals("—", TimeFormatting.formatElapsedSince(null, now))
        assertEquals("Just now", TimeFormatting.formatElapsedSince(now - 20_000L, now))
        assertEquals("15m ago", TimeFormatting.formatElapsedSince(now - 15 * 60_000L, now))
        assertEquals("2h ago", TimeFormatting.formatElapsedSince(now - 120 * 60_000L, now))
        assertEquals("2h 30m ago", TimeFormatting.formatElapsedSince(now - 150 * 60_000L, now))
        assertEquals("1d ago", TimeFormatting.formatElapsedSince(now - 24 * 60 * 60_000L, now))
        assertEquals("1d 3h ago", TimeFormatting.formatElapsedSince(now - 27 * 60 * 60_000L, now))
    }

    @Test
    fun formatDurationAndChronometer_formatEdgeValues() {
        assertEquals("0m", TimeFormatting.formatDurationSeconds(0))
        assertEquals("<1m", TimeFormatting.formatDurationSeconds(30))
        assertEquals("15m", TimeFormatting.formatDurationSeconds(900))
        assertEquals("2h", TimeFormatting.formatDurationSeconds(7200))
        assertEquals("1h 25m", TimeFormatting.formatDurationSeconds(5100))

        assertEquals("00:05", TimeFormatting.formatChronometer(5))
        assertEquals("12:34", TimeFormatting.formatChronometer(754))
        assertEquals("1:05:09", TimeFormatting.formatChronometer(3909))
    }

    @Test
    fun formatBabyAge_coversDaysWeeksMonthsYearsAndFuture() {
        val today = LocalDate.of(2027, 1, 2)
        assertNull(TimeFormatting.formatBabyAge(null, today))
        assertNull(TimeFormatting.formatBabyAge(today.plusDays(1).toEpochDay(), today))
        assertEquals("Born today", TimeFormatting.formatBabyAge(today.toEpochDay(), today))
        assertEquals("5d old", TimeFormatting.formatBabyAge(today.minusDays(5).toEpochDay(), today))
        assertEquals("3w old", TimeFormatting.formatBabyAge(today.minusDays(21).toEpochDay(), today))
        assertEquals("3w 2d", TimeFormatting.formatBabyAge(today.minusDays(23).toEpochDay(), today))
        assertEquals("1y old", TimeFormatting.formatBabyAge(today.minusYears(1).toEpochDay(), today))
        assertEquals("1y 2mo", TimeFormatting.formatBabyAge(today.minusYears(1).minusMonths(2).toEpochDay(), today))
    }

    @Test
    fun formatDayLabel_labelsTodayAndYesterday() {
        val today = LocalDate.of(2027, 1, 2)
        assertEquals("Today · 2 Jan", TimeFormatting.formatDayLabel(today, today))
        assertEquals("Yesterday · 1 Jan", TimeFormatting.formatDayLabel(today.minusDays(1), today))
    }
}
