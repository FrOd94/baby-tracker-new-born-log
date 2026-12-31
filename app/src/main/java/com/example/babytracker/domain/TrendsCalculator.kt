package com.example.babytracker.domain

import com.example.babytracker.data.local.DiaperEntry
import com.example.babytracker.data.local.FeedEntry
import com.example.babytracker.data.local.SleepSession
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

enum class TrendMetric(val label: String, val unit: String) {
    MILK_ML("Milk", "ml"),
    NURSING_MIN("Nursing", "min"),
    SLEEP_HOURS("Sleep", "hrs"),
    DIAPERS("Diapers", "changes"),
}

data class DailyMetricPoint(
    val date: LocalDate,
    val value: Float,
    val formattedValue: String,
)

data class TrendSeries(
    val metric: TrendMetric,
    val points: List<DailyMetricPoint>,
    val dailyAverage: Float,
    val total: Float,
    val maxValue: Float,
)

object TrendsCalculator {

    fun buildSevenDaySeries(
        metric: TrendMetric,
        today: LocalDate,
        feeds: List<FeedEntry>,
        diapers: List<DiaperEntry>,
        sleepSessions: List<SleepSession>,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): TrendSeries {
        val dates = (6 downTo 0).map { today.minusDays(it.toLong()) }
        val points = dates.map { date ->
            val summary = DayGrouping.summarize(date, feeds, diapers, sleepSessions, nowMillis, zoneId)
            val raw = when (metric) {
                TrendMetric.MILK_ML -> summary.totalMl.toFloat()
                TrendMetric.NURSING_MIN -> (summary.nursingSeconds / 60f)
                TrendMetric.SLEEP_HOURS -> (summary.sleepSeconds / 3600f)
                TrendMetric.DIAPERS -> summary.diaperCount.toFloat()
            }
            DailyMetricPoint(
                date = date,
                value = raw,
                formattedValue = formatMetricValue(metric, raw),
            )
        }
        val total = points.sumOf { it.value.toDouble() }.toFloat()
        val avg = if (points.isNotEmpty()) total / points.size else 0f
        val maxVal = points.maxOfOrNull { it.value } ?: 0f
        return TrendSeries(
            metric = metric,
            points = points,
            dailyAverage = avg,
            total = total,
            maxValue = maxVal,
        )
    }

    fun formatMetricValue(metric: TrendMetric, value: Float): String = when (metric) {
        TrendMetric.MILK_ML -> "${value.roundToInt()} ml"
        TrendMetric.NURSING_MIN -> "${value.roundToInt()} min"
        TrendMetric.SLEEP_HOURS -> {
            if (value == 0f) "0h"
            else {
                val totalMinutes = (value * 60f).roundToInt()
                val h = totalMinutes / 60
                val m = totalMinutes % 60
                if (m == 0) "${h}h" else "${h}h ${m}m"
            }
        }
        TrendMetric.DIAPERS -> "${value.roundToInt()}"
    }
}
