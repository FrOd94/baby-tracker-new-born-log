package com.example.babytracker.data

import com.example.babytracker.data.local.BreastSide
import com.example.babytracker.data.local.DiaperEntry
import com.example.babytracker.data.local.DiaperType
import com.example.babytracker.data.local.FeedEntry
import com.example.babytracker.data.local.FeedType
import com.example.babytracker.data.local.SleepSession
import kotlinx.coroutines.flow.Flow

interface BabyRepository {
    fun observeFeeds(): Flow<List<FeedEntry>>
    fun observeDiapers(): Flow<List<DiaperEntry>>
    fun observeSleepSessions(): Flow<List<SleepSession>>

    suspend fun logFeed(amountMl: Int, feedType: FeedType = FeedType.FORMULA, note: String? = null): Long
    suspend fun logBreastFeed(
        startedAtMillis: Long,
        leftSeconds: Int,
        rightSeconds: Int,
        lastSide: BreastSide,
        note: String? = null,
    ): Long

    suspend fun logDiaper(type: DiaperType, note: String? = null): Long

    suspend fun startSleep(startTimestamp: Long = System.currentTimeMillis()): Long
    suspend fun stopSleep(id: Long, endTimestamp: Long = System.currentTimeMillis())

    suspend fun updateFeed(entry: FeedEntry)
    suspend fun updateFeedAmount(id: Long, amountMl: Int)
    suspend fun updateFeedTimestamp(id: Long, timestamp: Long)
    suspend fun updateDiaper(entry: DiaperEntry)
    suspend fun updateDiaperTimestamp(id: Long, timestamp: Long)
    suspend fun updateSleep(session: SleepSession)

    suspend fun deleteFeed(id: Long): FeedEntry?
    suspend fun deleteDiaper(id: Long): DiaperEntry?
    suspend fun deleteSleep(id: Long): SleepSession?

    suspend fun restoreFeed(entry: FeedEntry)
    suspend fun restoreDiaper(entry: DiaperEntry)
    suspend fun restoreSleep(session: SleepSession)
}
