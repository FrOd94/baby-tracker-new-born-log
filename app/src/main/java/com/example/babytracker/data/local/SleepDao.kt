package com.example.babytracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SleepDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: SleepSession): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<SleepSession>)

    @Update
    suspend fun update(session: SleepSession)

    @Query("UPDATE sleep_sessions SET endTimestamp = :endTimestamp WHERE id = :id")
    suspend fun finishSession(id: Long, endTimestamp: Long)

    @Query("SELECT * FROM sleep_sessions WHERE id = :id")
    suspend fun getById(id: Long): SleepSession?

    @Query("SELECT * FROM sleep_sessions WHERE endTimestamp IS NULL ORDER BY startTimestamp DESC LIMIT 1")
    suspend fun getActive(): SleepSession?

    @Query("SELECT * FROM sleep_sessions ORDER BY startTimestamp DESC")
    suspend fun getAll(): List<SleepSession>

    @Query("DELETE FROM sleep_sessions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM sleep_sessions")
    suspend fun deleteAll()

    @Query("SELECT * FROM sleep_sessions ORDER BY startTimestamp DESC")
    fun observeAll(): Flow<List<SleepSession>>
}
