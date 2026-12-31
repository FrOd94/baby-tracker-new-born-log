package com.example.babytracker.data

import com.example.babytracker.data.backup.BackupManager
import com.example.babytracker.data.local.BreastSide
import com.example.babytracker.data.local.DiaperDao
import com.example.babytracker.data.local.DiaperEntry
import com.example.babytracker.data.local.DiaperType
import com.example.babytracker.data.local.FeedDao
import com.example.babytracker.data.local.FeedEntry
import com.example.babytracker.data.local.FeedType
import com.example.babytracker.data.local.SleepDao
import com.example.babytracker.data.local.SleepSession
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultBabyRepository @Inject constructor(
    private val feedDao: FeedDao,
    private val diaperDao: DiaperDao,
    private val sleepDao: SleepDao,
    private val backupManager: BackupManager,
) : BabyRepository {

    override fun observeFeeds(): Flow<List<FeedEntry>> = feedDao.observeAll()

    override fun observeDiapers(): Flow<List<DiaperEntry>> = diaperDao.observeAll()

    override fun observeSleepSessions(): Flow<List<SleepSession>> = sleepDao.observeAll()

    override suspend fun logFeed(amountMl: Int, feedType: FeedType, note: String?): Long {
        val id = feedDao.insert(
            FeedEntry(
                timestamp = System.currentTimeMillis(),
                amountMl = amountMl,
                feedType = feedType,
                note = note?.trim()?.takeIf { it.isNotEmpty() },
            ),
        )
        backupManager.scheduleAutoBackup()
        return id
    }

    override suspend fun logBreastFeed(
        startedAtMillis: Long,
        leftSeconds: Int,
        rightSeconds: Int,
        lastSide: BreastSide,
        note: String?,
    ): Long {
        val safeLeft = leftSeconds.coerceAtLeast(0)
        val safeRight = rightSeconds.coerceAtLeast(0)
        val id = feedDao.insert(
            FeedEntry(
                timestamp = startedAtMillis,
                amountMl = 0,
                feedType = FeedType.BREAST,
                leftSeconds = safeLeft,
                rightSeconds = safeRight,
                durationSeconds = safeLeft + safeRight,
                lastSide = lastSide.name,
                note = note?.trim()?.takeIf { it.isNotEmpty() },
            ),
        )
        backupManager.scheduleAutoBackup()
        return id
    }

    override suspend fun logDiaper(type: DiaperType, note: String?): Long {
        val id = diaperDao.insert(
            DiaperEntry(
                timestamp = System.currentTimeMillis(),
                type = type,
                note = note?.trim()?.takeIf { it.isNotEmpty() },
            ),
        )
        backupManager.scheduleAutoBackup()
        return id
    }

    override suspend fun startSleep(startTimestamp: Long): Long {
        val existing = sleepDao.getActive()
        if (existing != null) return existing.id
        val id = sleepDao.insert(SleepSession(startTimestamp = startTimestamp, endTimestamp = null))
        backupManager.scheduleAutoBackup()
        return id
    }

    override suspend fun stopSleep(id: Long, endTimestamp: Long) {
        sleepDao.finishSession(id, endTimestamp)
        backupManager.scheduleAutoBackup()
    }

    override suspend fun updateFeed(entry: FeedEntry) {
        feedDao.update(
            entry.copy(
                note = entry.note?.trim()?.takeIf { it.isNotEmpty() },
                durationSeconds = if (entry.feedType == FeedType.BREAST) {
                    (entry.leftSeconds + entry.rightSeconds).coerceAtLeast(0)
                } else 0,
            ),
        )
        backupManager.scheduleAutoBackup()
    }

    override suspend fun updateFeedAmount(id: Long, amountMl: Int) {
        feedDao.updateAmount(id, amountMl)
        backupManager.scheduleAutoBackup()
    }

    override suspend fun updateFeedTimestamp(id: Long, timestamp: Long) {
        feedDao.updateTimestamp(id, timestamp)
        backupManager.scheduleAutoBackup()
    }

    override suspend fun updateDiaper(entry: DiaperEntry) {
        diaperDao.update(entry.copy(note = entry.note?.trim()?.takeIf { it.isNotEmpty() }))
        backupManager.scheduleAutoBackup()
    }

    override suspend fun updateDiaperTimestamp(id: Long, timestamp: Long) {
        diaperDao.updateTimestamp(id, timestamp)
        backupManager.scheduleAutoBackup()
    }

    override suspend fun updateSleep(session: SleepSession) {
        sleepDao.update(session.copy(note = session.note?.trim()?.takeIf { it.isNotEmpty() }))
        backupManager.scheduleAutoBackup()
    }

    override suspend fun deleteFeed(id: Long): FeedEntry? {
        val entry = feedDao.getById(id) ?: return null
        feedDao.deleteById(id)
        backupManager.scheduleAutoBackup()
        return entry
    }

    override suspend fun deleteDiaper(id: Long): DiaperEntry? {
        val entry = diaperDao.getById(id) ?: return null
        diaperDao.deleteById(id)
        backupManager.scheduleAutoBackup()
        return entry
    }

    override suspend fun deleteSleep(id: Long): SleepSession? {
        val session = sleepDao.getById(id) ?: return null
        sleepDao.deleteById(id)
        backupManager.scheduleAutoBackup()
        return session
    }

    override suspend fun restoreFeed(entry: FeedEntry) {
        feedDao.insert(entry)
        backupManager.scheduleAutoBackup()
    }

    override suspend fun restoreDiaper(entry: DiaperEntry) {
        diaperDao.insert(entry)
        backupManager.scheduleAutoBackup()
    }

    override suspend fun restoreSleep(session: SleepSession) {
        sleepDao.insert(session)
        backupManager.scheduleAutoBackup()
    }
}
