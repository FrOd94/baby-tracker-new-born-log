package com.example.babytracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class DiaperType(val label: String) {
    WET("Wet"),
    DIRTY("Dirty"),
    BOTH("Both");

    companion object {
        fun fromStored(value: String?): DiaperType =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: WET
    }
}

/**
 * A single diaper change. v1 rows migrate seamlessly with null [note].
 */
@Entity(tableName = "diapers")
data class DiaperEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val timestamp: Long,
    val type: DiaperType,
    val note: String? = null,
)
