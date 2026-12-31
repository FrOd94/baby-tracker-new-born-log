package com.example.babytracker.domain

import java.time.Instant
import java.time.LocalDate
import java.time.Period
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

object TimeFormatting {

    private val timeFormatter24: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val timeFormatter12: DateTimeFormatter = DateTimeFormatter.ofPattern("h:mm a")
    private val dayHeaderFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, d MMM")
    private val shortDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM")
    private val dateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM, HH:mm")

    fun formatTime(epochMillis: Long, is24Hour: Boolean = true): String {
        val zdt = Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault())
        return zdt.format(if (is24Hour) timeFormatter24 else timeFormatter12)
    }

    fun formatDayLabel(date: LocalDate, today: LocalDate = LocalDate.now()): String = when (date) {
        today -> "Today · ${date.format(shortDateFormatter)}"
        today.minusDays(1) -> "Yesterday · ${date.format(shortDateFormatter)}"
        else -> date.format(dayHeaderFormatter)
    }

    fun formatDateTimeCompact(epochMillis: Long): String =
        Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).format(dateTimeFormatter)

    fun formatElapsedSince(eventMillis: Long?, nowMillis: Long = System.currentTimeMillis()): String {
        if (eventMillis == null) return "—"
        val diffMinutes = ((nowMillis - eventMillis) / 60_000L).coerceAtLeast(0L)
        return when {
            diffMinutes < 1 -> "Just now"
            diffMinutes < 60 -> "${diffMinutes}m ago"
            diffMinutes < 24 * 60 -> {
                val h = diffMinutes / 60
                val m = diffMinutes % 60
                if (m == 0L) "${h}h ago" else "${h}h ${m}m ago"
            }
            else -> {
                val d = diffMinutes / (24 * 60)
                val h = (diffMinutes % (24 * 60)) / 60
                if (h == 0L) "${d}d ago" else "${d}d ${h}h ago"
            }
        }
    }

    fun formatDurationSeconds(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        return when {
            hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
            hours > 0 -> "${hours}h"
            minutes > 0 -> "${minutes}m"
            safe > 0 -> "<1m"
            else -> "0m"
        }
    }

    fun formatChronometer(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        val seconds = safe % 60
        return if (hours > 0) {
            "%d:%02d:%02d".format(hours, minutes, seconds)
        } else {
            "%02d:%02d".format(minutes, seconds)
        }
    }

    fun formatBabyAge(birthDateEpochDay: Long?, today: LocalDate = LocalDate.now()): String? {
        if (birthDateEpochDay == null) return null
        val birth = LocalDate.ofEpochDay(birthDateEpochDay)
        if (birth.isAfter(today)) return null
        val totalDays = ChronoUnit.DAYS.between(birth, today)
        return when {
            totalDays == 0L -> "Born today"
            totalDays < 14L -> "${totalDays}d old"
            totalDays < 60L -> {
                val weeks = totalDays / 7
                val days = totalDays % 7
                if (days == 0L) "${weeks}w old" else "${weeks}w ${days}d"
            }
            else -> {
                val period = Period.between(birth, today)
                when {
                    period.years > 0 && period.months > 0 -> "${period.years}y ${period.months}mo"
                    period.years > 0 -> "${period.years}y old"
                    else -> "${period.months}mo ${period.days}d"
                }
            }
        }
    }
}
