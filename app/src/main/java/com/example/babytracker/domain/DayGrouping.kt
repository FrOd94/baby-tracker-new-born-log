package com.example.babytracker.domain

import com.example.babytracker.data.local.DiaperEntry
import com.example.babytracker.data.local.DiaperType
import com.example.babytracker.data.local.FeedEntry
import com.example.babytracker.data.local.FeedType
import com.example.babytracker.data.local.SleepSession
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

// ---- Scrub constants ----
const val SCRUB_MIN_ML = 10
const val SCRUB_MAX_ML = 500
const val SCRUB_STEP_ML = 10
const val SCRUB_DEFAULT_ML = 60

/** Snaps a raw ml value onto the 10 ml grid and clamps it into 10..500. */
fun snapScrub(value: Float): Int =
    ((value / SCRUB_STEP_ML).roundToInt() * SCRUB_STEP_ML).coerceIn(SCRUB_MIN_ML, SCRUB_MAX_ML)

/** Calendar day (device timezone) an epoch-millis timestamp falls on. */
fun Long.asLocalDate(zoneId: ZoneId = ZoneId.systemDefault()): LocalDate =
    Instant.ofEpochMilli(this).atZone(zoneId).toLocalDate()

enum class HistoryFilter(val label: String) {
    ALL("All"),
    FEEDS("Feeds"),
    DIAPERS("Diapers"),
    SLEEP("Sleep"),
}

// ---- Aggregates ----

data class DaySummary(
    val totalMl: Int,
    val bottleFeedCount: Int,
    val nursingFeedCount: Int,
    val nursingSeconds: Int,
    val wetCount: Int,
    val dirtyCount: Int,
    val bothCount: Int,
    val sleepCount: Int,
    val sleepSeconds: Long,
) {
    val feedCount: Int get() = bottleFeedCount + nursingFeedCount
    val diaperCount: Int get() = wetCount + dirtyCount + bothCount
    val nursingMinutes: Int get() = (nursingSeconds / 60f).roundToInt()

    companion object {
        val Empty = DaySummary(
            totalMl = 0,
            bottleFeedCount = 0,
            nursingFeedCount = 0,
            nursingSeconds = 0,
            wetCount = 0,
            dirtyCount = 0,
            bothCount = 0,
            sleepCount = 0,
            sleepSeconds = 0L,
        )
    }
}

sealed interface DayEvent {
    val timestamp: Long

    data class Feed(val entry: FeedEntry) : DayEvent {
        override val timestamp: Long get() = entry.timestamp
    }

    data class Diaper(val entry: DiaperEntry) : DayEvent {
        override val timestamp: Long get() = entry.timestamp
    }

    data class Sleep(val session: SleepSession) : DayEvent {
        override val timestamp: Long get() = session.startTimestamp
    }
}

/** One calendar day: chronological entries (oldest first) plus that day's totals. */
data class DayGroup(
    val date: LocalDate,
    val events: List<DayEvent>,
    val summary: DaySummary,
)

/**
 * Pure grouping and aggregation logic. Keeps all sleep overlap math accurate
 * across midnight boundaries while remaining simple and unit-testable.
 */
object DayGrouping {

    fun summarize(
        date: LocalDate,
        feeds: List<FeedEntry>,
        diapers: List<DiaperEntry>,
        sleepSessions: List<SleepSession> = emptyList(),
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): DaySummary {
        val dayFeeds = feeds.filter { it.timestamp.asLocalDate(zoneId) == date }
        val dayDiapers = diapers.filter { it.timestamp.asLocalDate(zoneId) == date }
        val dayStartMillis = date.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val dayEndMillis = date.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli()

        var sleepSeconds = 0L
        var sleepCount = 0
        sleepSessions.forEach { session ->
            val end = session.endTimestamp ?: nowMillis
            val overlapStart = maxOf(session.startTimestamp, dayStartMillis)
            val overlapEnd = minOf(end, dayEndMillis)
            if (overlapEnd > overlapStart) {
                sleepSeconds += (overlapEnd - overlapStart) / 1000L
            }
            if (session.startTimestamp.asLocalDate(zoneId) == date) {
                sleepCount++
            }
        }

        val bottleFeeds = dayFeeds.filter { it.feedType.usesVolume }
        val nursingFeeds = dayFeeds.filter { it.feedType == FeedType.BREAST }

        return DaySummary(
            totalMl = bottleFeeds.sumOf { it.amountMl },
            bottleFeedCount = bottleFeeds.size,
            nursingFeedCount = nursingFeeds.size,
            nursingSeconds = nursingFeeds.sumOf {
                if (it.durationSeconds > 0) it.durationSeconds else it.leftSeconds + it.rightSeconds
            },
            wetCount = dayDiapers.count { it.type == DiaperType.WET },
            dirtyCount = dayDiapers.count { it.type == DiaperType.DIRTY },
            bothCount = dayDiapers.count { it.type == DiaperType.BOTH },
            sleepCount = sleepCount,
            sleepSeconds = sleepSeconds,
        )
    }

    /**
     * Merges feeds, diapers, and sleep sessions into per-day groups:
     * newest day first, chronological (oldest first) within each day.
     */
    fun groupByDay(
        feeds: List<FeedEntry>,
        diapers: List<DiaperEntry>,
        sleepSessions: List<SleepSession> = emptyList(),
        filter: HistoryFilter = HistoryFilter.ALL,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): List<DayGroup> {
        val feedEvents = if (filter == HistoryFilter.ALL || filter == HistoryFilter.FEEDS) {
            feeds.map { DayEvent.Feed(it) }
        } else emptyList()
        val diaperEvents = if (filter == HistoryFilter.ALL || filter == HistoryFilter.DIAPERS) {
            diapers.map { DayEvent.Diaper(it) }
        } else emptyList()
        val sleepEvents = if (filter == HistoryFilter.ALL || filter == HistoryFilter.SLEEP) {
            sleepSessions.map { DayEvent.Sleep(it) }
        } else emptyList()

        val events = feedEvents + diaperEvents + sleepEvents
        return events
            .groupBy { it.timestamp.asLocalDate(zoneId) }
            .entries
            .sortedByDescending { it.key }
            .map { (date, dayEvents) ->
                DayGroup(
                    date = date,
                    events = dayEvents.sortedBy { it.timestamp },
                    summary = summarize(date, feeds, diapers, sleepSessions, nowMillis, zoneId),
                )
            }
    }
}
