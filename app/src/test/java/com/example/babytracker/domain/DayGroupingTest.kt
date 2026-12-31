package com.example.babytracker.domain

import com.example.babytracker.data.local.DiaperEntry
import com.example.babytracker.data.local.DiaperType
import com.example.babytracker.data.local.FeedEntry
import com.example.babytracker.data.local.FeedType
import com.example.babytracker.data.local.SleepSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class DayGroupingTest {

    private val zone = ZoneId.of("UTC")

    private fun ts(date: LocalDate, hour: Int, minute: Int): Long =
        LocalDateTime.of(date, LocalTime.of(hour, minute))
            .atZone(zone).toInstant().toEpochMilli()

    @Test
    fun `snapScrub snaps to 10 ml grid and clamps`() {
        assertEquals(60, snapScrub(60f))
        assertEquals(60, snapScrub(64f))
        assertEquals(70, snapScrub(66f))
        assertEquals(10, snapScrub(5f))
        assertEquals(10, snapScrub(-200f))
        assertEquals(500, snapScrub(540f))
        assertEquals(500, snapScrub(9999f))
    }

    @Test
    fun `summarize totals bottle ml, nursing seconds, diapers and sleep`() {
        val day = LocalDate.of(2026, 6, 15)
        val feeds = listOf(
            FeedEntry(1, ts(day, 8, 0), amountMl = 60, feedType = FeedType.FORMULA),
            FeedEntry(2, ts(day, 12, 0), amountMl = 90, feedType = FeedType.PUMPED),
            FeedEntry(3, ts(day, 15, 0), amountMl = 0, feedType = FeedType.BREAST, leftSeconds = 300, rightSeconds = 600, durationSeconds = 900),
        )
        val diapers = listOf(
            DiaperEntry(1, ts(day, 9, 0), DiaperType.WET),
            DiaperEntry(2, ts(day, 11, 0), DiaperType.DIRTY),
            DiaperEntry(3, ts(day, 13, 0), DiaperType.BOTH),
            DiaperEntry(4, ts(day, 14, 0), DiaperType.WET),
        )
        val sleeps = listOf(
            SleepSession(1, ts(day, 10, 0), ts(day, 11, 30)),
        )
        val summary = DayGrouping.summarize(day, feeds, diapers, sleeps, zoneId = zone)
        assertEquals(150, summary.totalMl)
        assertEquals(2, summary.bottleFeedCount)
        assertEquals(1, summary.nursingFeedCount)
        assertEquals(900, summary.nursingSeconds)
        assertEquals(3, summary.feedCount)
        assertEquals(2, summary.wetCount)
        assertEquals(1, summary.dirtyCount)
        assertEquals(1, summary.bothCount)
        assertEquals(4, summary.diaperCount)
        assertEquals(1, summary.sleepCount)
        assertEquals(5400L, summary.sleepSeconds)
    }

    @Test
    fun `sleep spanning midnight splits duration accurately across both days`() {
        val day1 = LocalDate.of(2026, 6, 15)
        val day2 = day1.plusDays(1)
        val sleeps = listOf(
            SleepSession(1, ts(day1, 23, 0), ts(day2, 2, 0)),
        )
        val s1 = DayGrouping.summarize(day1, emptyList(), emptyList(), sleeps, zoneId = zone)
        val s2 = DayGrouping.summarize(day2, emptyList(), emptyList(), sleeps, zoneId = zone)
        assertEquals(3600L, s1.sleepSeconds)
        assertEquals(7200L, s2.sleepSeconds)
        assertEquals(1, s1.sleepCount)
        assertEquals(0, s2.sleepCount)
    }

    @Test
    fun `groupByDay respects history filters`() {
        val day = LocalDate.of(2026, 6, 15)
        val feeds = listOf(FeedEntry(1, ts(day, 10, 0), 60))
        val diapers = listOf(DiaperEntry(1, ts(day, 10, 30), DiaperType.BOTH))
        val sleeps = listOf(SleepSession(1, ts(day, 11, 0), ts(day, 12, 0)))

        val all = DayGrouping.groupByDay(feeds, diapers, sleeps, HistoryFilter.ALL, zoneId = zone)
        assertEquals(3, all.single().events.size)

        val onlySleep = DayGrouping.groupByDay(feeds, diapers, sleeps, HistoryFilter.SLEEP, zoneId = zone)
        assertTrue(onlySleep.single().events.single() is DayEvent.Sleep)
    }

    @Test
    fun `trends calculator computes 7 day totals and averages`() {
        val today = LocalDate.of(2026, 6, 15)
        val feeds = listOf(
            FeedEntry(1, ts(today, 8, 0), 100),
            FeedEntry(2, ts(today.minusDays(2), 9, 0), 180),
        )
        val series = TrendsCalculator.buildSevenDaySeries(
            TrendMetric.MILK_ML,
            today,
            feeds,
            emptyList(),
            emptyList(),
            zoneId = zone,
        )
        assertEquals(7, series.points.size)
        assertEquals(280f, series.total, 0.01f)
        assertEquals(40f, series.dailyAverage, 0.01f)
        assertEquals(180f, series.maxValue, 0.01f)
    }

    @Test
    fun `time formatting produces readable baby ages and elapsed times`() {
        val today = LocalDate.of(2026, 6, 30)
        assertEquals("Born today", TimeFormatting.formatBabyAge(today.toEpochDay(), today))
        assertEquals("5d old", TimeFormatting.formatBabyAge(today.minusDays(5).toEpochDay(), today))
        assertEquals("3w 2d", TimeFormatting.formatBabyAge(today.minusDays(23).toEpochDay(), today))
        assertEquals("2h 15m", TimeFormatting.formatDurationSeconds(8100L))
        assertEquals("05:09", TimeFormatting.formatChronometer(309L))
        assertEquals("1:02:03", TimeFormatting.formatChronometer(3723L))
    }
}
