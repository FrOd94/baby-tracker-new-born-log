package com.example.babytracker.domain

import com.example.babytracker.data.backup.BackupSerializer
import com.example.babytracker.data.local.DiaperEntry
import com.example.babytracker.data.local.DiaperType
import com.example.babytracker.data.local.FeedEntry
import com.example.babytracker.data.local.FeedType
import com.example.babytracker.data.local.SleepSession
import com.example.babytracker.data.prefs.BabyProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class TrendsAndExporterTest {

    private val zone = ZoneOffset.UTC
    private val today = LocalDate.of(2027, 1, 2)

    private fun epochAt(date: LocalDate, hour: Int, minute: Int = 0): Long =
        date.atTime(hour, minute).atZone(zone).toInstant().toEpochMilli()

    @Test
    fun buildSevenDaySeries_computesTotalsAveragesAndEmptyDays() {
        val feeds = listOf(
            FeedEntry(id = 1, timestamp = epochAt(today, 9), amountMl = 120, feedType = FeedType.FORMULA),
            FeedEntry(id = 2, timestamp = epochAt(today.minusDays(2), 10), amountMl = 90, feedType = FeedType.PUMPED),
        )
        val series = TrendsCalculator.buildSevenDaySeries(
            metric = TrendMetric.MILK_ML,
            today = today,
            feeds = feeds,
            diapers = emptyList(),
            sleepSessions = emptyList(),
            nowMillis = epochAt(today, 12),
            zoneId = zone,
        )
        assertEquals(7, series.points.size)
        assertEquals(210f, series.total, 0.01f)
        assertEquals(30f, series.dailyAverage, 0.01f)
        assertEquals(120f, series.maxValue, 0.01f)
        assertEquals("0 ml", series.points.first().formattedValue)
        assertEquals("120 ml", series.points.last().formattedValue)
    }

    @Test
    fun formatMetricValue_handlesSleepRoundingProperly() {
        assertEquals("0h", TrendsCalculator.formatMetricValue(TrendMetric.SLEEP_HOURS, 0f))
        assertEquals("2h", TrendsCalculator.formatMetricValue(TrendMetric.SLEEP_HOURS, 2f))
        assertEquals("1h 30m", TrendsCalculator.formatMetricValue(TrendMetric.SLEEP_HOURS, 1.5f))
        assertEquals("45 min", TrendsCalculator.formatMetricValue(TrendMetric.NURSING_MIN, 45.2f))
        assertEquals("6", TrendsCalculator.formatMetricValue(TrendMetric.DIAPERS, 6f))
    }

    @Test
    fun pediatricianSummary_includesTotalsAveragesAndDiaperBreakdown() {
        val feeds = listOf(
            FeedEntry(id = 1, timestamp = epochAt(today, 8), amountMl = 100, feedType = FeedType.FORMULA),
            FeedEntry(id = 2, timestamp = epochAt(today, 11), feedType = FeedType.BREAST, leftSeconds = 600, rightSeconds = 600, durationSeconds = 1200),
        )
        val diapers = listOf(
            DiaperEntry(id = 1, timestamp = epochAt(today, 9), type = DiaperType.WET),
            DiaperEntry(id = 2, timestamp = epochAt(today, 10), type = DiaperType.BOTH),
        )
        val sleeps = listOf(
            SleepSession(id = 1, startTimestamp = epochAt(today, 1), endTimestamp = epochAt(today, 3)),
        )
        val text = PediatricianSummaryExporter.buildTextSummary(
            days = 7,
            today = today,
            babyProfile = BabyProfile(name = "Maya", birthDateEpochDay = today.minusDays(21).toEpochDay()),
            feeds = feeds,
            diapers = diapers,
            sleepSessions = sleeps,
            nowMillis = epochAt(today, 12),
            zoneId = zone,
        )
        assertTrue(text.contains("Maya — 7-Day Summary"))
        assertTrue(text.contains("3w old"))
        assertTrue(text.contains("100 ml total"))
        assertTrue(text.contains("20m total"))
        assertTrue(text.contains("2h total"))
        assertTrue(text.contains("Wet: 1, Dirty: 0, Both: 1"))
    }

    @Test
    fun backupDedupKeys_areStableAndDistinguishChanges() {
        val a = FeedEntry(id = 1, timestamp = 1_000L, amountMl = 90, feedType = FeedType.FORMULA, note = "calm")
        val sameWithDiffId = a.copy(id = 99)
        val diffNote = a.copy(note = "fussy")
        assertEquals(BackupSerializer.feedDedupKey(a), BackupSerializer.feedDedupKey(sameWithDiffId))
        assertNotEquals(BackupSerializer.feedDedupKey(a), BackupSerializer.feedDedupKey(diffNote))

        val d = DiaperEntry(id = 1, timestamp = 2_000L, type = DiaperType.WET)
        assertEquals(BackupSerializer.diaperDedupKey(d), BackupSerializer.diaperDedupKey(d.copy(id = 5)))
        assertNotEquals(BackupSerializer.diaperDedupKey(d), BackupSerializer.diaperDedupKey(d.copy(type = DiaperType.DIRTY)))

        val s = SleepSession(id = 1, startTimestamp = 3_000L, endTimestamp = null)
        assertEquals(BackupSerializer.sleepDedupKey(s), BackupSerializer.sleepDedupKey(s.copy(id = 7)))
        assertNotEquals(BackupSerializer.sleepDedupKey(s), BackupSerializer.sleepDedupKey(s.copy(endTimestamp = 4_000L)))
    }
}
