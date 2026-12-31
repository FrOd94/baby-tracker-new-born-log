package com.example.babytracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class FeedType(val label: String) {
    FORMULA("Formula"),
    BREAST("Breast"),
    PUMPED("Pumped");

    val usesVolume: Boolean get() = this != BREAST

    companion object {
        fun fromStored(value: String?): FeedType =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: FORMULA
    }
}

enum class BreastSide(val label: String, val shortLabel: String) {
    LEFT("Left", "L"),
    RIGHT("Right", "R");

    val opposite: BreastSide get() = if (this == LEFT) RIGHT else LEFT

    companion object {
        fun fromStored(value: String?): BreastSide? =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) }
    }
}

/**
 * A single feeding entry (formula, pumped, or breastfeeding).
 * v1 rows migrate seamlessly as [FeedType.FORMULA] with zeroed timer columns.
 */
@Entity(tableName = "feeds")
data class FeedEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    /** Epoch millis of the feeding (start time for nursing, log time for bottle). */
    val timestamp: Long,
    /** Volume in ml for Formula / Pumped (0 for Breast). */
    val amountMl: Int = 0,
    val feedType: FeedType = FeedType.FORMULA,
    /** Elapsed nursing seconds on the left side (0 for bottle feeds). */
    val leftSeconds: Int = 0,
    /** Elapsed nursing seconds on the right side (0 for bottle feeds). */
    val rightSeconds: Int = 0,
    /** Total nursing seconds (leftSeconds + rightSeconds for breast feeds). */
    val durationSeconds: Int = 0,
    /** Last side nursed ("LEFT" / "RIGHT") to suggest opposite side next time. */
    val lastSide: String? = null,
    val note: String? = null,
)
