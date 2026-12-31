package com.example.babytracker.data

import com.example.babytracker.data.local.BreastSide
import com.example.babytracker.data.local.DiaperEntry
import com.example.babytracker.data.local.DiaperType
import com.example.babytracker.data.local.FeedEntry
import com.example.babytracker.data.local.FeedType
import com.example.babytracker.data.local.SleepSession
import kotlinx.coroutines.flow.MutableStateFlow

class FakeBabyRepository : BabyRepository {

    private val feedsState = MutableStateFlow<List<FeedEntry>>(emptyList())
    private val diapersState = MutableStateFlow<List<DiaperEntry>>(emptyList())
    private val sleepState = MutableStateFlow<List<SleepSession>>(emptyList())

    private var nextFeedId = 1L
    private var nextDiaperId = 1L
    private var nextSleepId = 1L

    override fun observeFeeds(): MutableStateFlow<List<FeedEntry>> = feedsState
    override fun observeDiapers(): MutableStateFlow<List<DiaperEntry>> = diapersState
    override fun observeSleepSessions(): MutableStateFlow<List<SleepSession>> = sleepState

    override suspend fun logFeed(amountMl: Int, feedType: FeedType, note: String?): Long {
        val id = nextFeedId++
        feedsState.value = feedsState.value + FeedEntry(
            id = id,
            timestamp = System.currentTimeMillis(),
            amountMl = amountMl,
            feedType = feedType,
            note = note,
        )
        return id
    }

    override suspend fun logBreastFeed(
        startedAtMillis: Long,
        leftSeconds: Int,
        rightSeconds: Int,
        lastSide: BreastSide,
        note: String?,
    ): Long {
        val id = nextFeedId++
        feedsState.value = feedsState.value + FeedEntry(
            id = id,
            timestamp = startedAtMillis,
            amountMl = 0,
            feedType = FeedType.BREAST,
            leftSeconds = leftSeconds,
            rightSeconds = rightSeconds,
            durationSeconds = leftSeconds + rightSeconds,
            lastSide = lastSide.name,
            note = note,
        )
        return id
    }

    override suspend fun logDiaper(type: DiaperType, note: String?): Long {
        val id = nextDiaperId++
        diapersState.value = diapersState.value + DiaperEntry(
            id = id,
            timestamp = System.currentTimeMillis(),
            type = type,
            note = note,
        )
        return id
    }

    override suspend fun startSleep(startTimestamp: Long): Long {
        val existing = sleepState.value.firstOrNull { it.isActive }
        if (existing != null) return existing.id
        val id = nextSleepId++
        sleepState.value = sleepState.value + SleepSession(id = id, startTimestamp = startTimestamp)
        return id
    }

    override suspend fun stopSleep(id: Long, endTimestamp: Long) {
        sleepState.value = sleepState.value.map {
            if (it.id == id) it.copy(endTimestamp = endTimestamp) else it
        }
    }

    override suspend fun updateFeed(entry: FeedEntry) {
        feedsState.value = feedsState.value.map { if (it.id == entry.id) entry else it }
    }

    override suspend fun updateFeedAmount(id: Long, amountMl: Int) {
        feedsState.value = feedsState.value.map { if (it.id == id) it.copy(amountMl = amountMl) else it }
    }

    override suspend fun updateFeedTimestamp(id: Long, timestamp: Long) {
        feedsState.value = feedsState.value.map { if (it.id == id) it.copy(timestamp = timestamp) else it }
    }

    override suspend fun updateDiaper(entry: DiaperEntry) {
        diapersState.value = diapersState.value.map { if (it.id == entry.id) entry else it }
    }

    override suspend fun updateDiaperTimestamp(id: Long, timestamp: Long) {
        diapersState.value = diapersState.value.map { if (it.id == id) it.copy(timestamp = timestamp) else it }
    }

    override suspend fun updateSleep(session: SleepSession) {
        sleepState.value = sleepState.value.map { if (it.id == session.id) session else it }
    }

    override suspend fun deleteFeed(id: Long): FeedEntry? {
        val entry = feedsState.value.find { it.id == id } ?: return null
        feedsState.value = feedsState.value.filterNot { it.id == id }
        return entry
    }

    override suspend fun deleteDiaper(id: Long): DiaperEntry? {
        val entry = diapersState.value.find { it.id == id } ?: return null
        diapersState.value = diapersState.value.filterNot { it.id == id }
        return entry
    }

    override suspend fun deleteSleep(id: Long): SleepSession? {
        val session = sleepState.value.find { it.id == id } ?: return null
        sleepState.value = sleepState.value.filterNot { it.id == id }
        return session
    }

    override suspend fun restoreFeed(entry: FeedEntry) {
        feedsState.value = feedsState.value + entry
    }

    override suspend fun restoreDiaper(entry: DiaperEntry) {
        diapersState.value = diapersState.value + entry
    }

    override suspend fun restoreSleep(session: SleepSession) {
        sleepState.value = sleepState.value + session
    }
}
