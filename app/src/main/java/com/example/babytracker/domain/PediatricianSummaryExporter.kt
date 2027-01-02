package com.example.babytracker.domain

import com.example.babytracker.data.local.DiaperEntry
import com.example.babytracker.data.local.FeedEntry
import com.example.babytracker.data.local.SleepSession
import com.example.babytracker.data.prefs.BabyProfile
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/**
 * Formats a concise, offline plain-text summary suitable for sharing with a pediatrician or partner
 * via Android's native share sheet (no permissions or network required).
 */
object PediatricianSummaryExporter {
    private val dateFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy")

    fun buildTextSummary(
        days: Int,
        today: LocalDate,
        babyProfile: BabyProfile,
        feeds: List<FeedEntry>,
        diapers: List<DiaperEntry>,
        sleepSessions: List<SleepSession>,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): String {
        val safeDays = days.coerceIn(1, 90)
        val dates = ((safeDays - 1) downTo 0).map { today.minusDays(it.toLong()) }
        val startDate = dates.first()

        val summaries = dates.map { d ->
            DayGrouping.summarize(d, feeds, diapers, sleepSessions, nowMillis, zoneId)
        }
        val totalMl = summaries.sumOf { it.totalMl }
        val totalNursingSec = summaries.sumOf { it.nursingSeconds.toLong() }
        val totalSleepSec = summaries.sumOf { it.sleepSeconds }
        val totalFeeds = summaries.sumOf { it.feedCount }
        val wetCount = summaries.sumOf { it.wetCount }
        val dirtyCount = summaries.sumOf { it.dirtyCount }
        val bothCount = summaries.sumOf { it.bothCount }
        val totalDiapers = wetCount + dirtyCount + bothCount

        val avgMl = totalMl.toFloat() / safeDays
        val avgNursingSec = totalNursingSec / safeDays
        val avgSleepSec = totalSleepSec / safeDays
        val avgDiapers = totalDiapers.toFloat() / safeDays

        val titleName = babyProfile.name.trim().ifEmpty { "Baby" }
        val ageLine = TimeFormatting.formatBabyAge(babyProfile.birthDateEpochDay, today)

        return buildString {
            appendLine("$titleName — $safeDays-Day Summary")
            if (ageLine != null) appendLine("Age: $ageLine")
            appendLine("Period: ${startDate.format(dateFmt)} – ${today.format(dateFmt)}")
            appendLine()
            appendLine("• Feeds: $totalFeeds total (${"%.1f".format(totalFeeds.toFloat() / safeDays)}/day)")
            appendLine("• Bottle milk: $totalMl ml total (${avgMl.roundToInt()} ml/day avg)")
            appendLine("• Nursing: ${TimeFormatting.formatDurationSeconds(totalNursingSec)} total (${TimeFormatting.formatDurationSeconds(avgNursingSec)}/day avg)")
            appendLine("• Sleep: ${TimeFormatting.formatDurationSeconds(totalSleepSec)} total (${TimeFormatting.formatDurationSeconds(avgSleepSec)}/day avg)")
            appendLine("• Diapers: $totalDiapers total (${"%.1f".format(avgDiapers)}/day avg) — Wet: $wetCount, Dirty: $dirtyCount, Both: $bothCount")
            appendLine()
            append("Generated offline with Newborn Log")
        }
    }
}
