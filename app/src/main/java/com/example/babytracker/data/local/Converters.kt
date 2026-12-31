package com.example.babytracker.data.local

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromDiaperType(type: DiaperType): String = type.name

    @TypeConverter
    fun toDiaperType(value: String): DiaperType = DiaperType.fromStored(value)

    @TypeConverter
    fun fromFeedType(type: FeedType): String = type.name

    @TypeConverter
    fun toFeedType(value: String): FeedType = FeedType.fromStored(value)
}
