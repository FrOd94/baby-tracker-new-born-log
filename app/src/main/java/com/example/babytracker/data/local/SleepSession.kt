package com.example.babytracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A single sleep session. While [endTimestamp] is null the baby is actively
 * sleeping — persisted in Room so it survives app kills and device reboots
 * without requiring a foreground notification service.
 */
@Entity(tableName = "sleep_sessions")
data class SleepSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val startTimestamp: Long,
    val endTimestamp: Long? = null,
    val note: String? = null,
) {
    val isActive: Boolean get() = endTimestamp == null

    fun durationMillis(nowMillis: Long = System.currentTimeMillis()): Long =
        ((endTimestamp ?: nowMillis) - startTimestamp).coerceAtLeast(0L)
}
