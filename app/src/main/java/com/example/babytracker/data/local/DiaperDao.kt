package com.example.babytracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DiaperDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: DiaperEntry): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<DiaperEntry>)

    @Update
    suspend fun update(entry: DiaperEntry)

    @Query("UPDATE diapers SET timestamp = :timestamp WHERE id = :id")
    suspend fun updateTimestamp(id: Long, timestamp: Long)

    @Query("SELECT * FROM diapers WHERE id = :id")
    suspend fun getById(id: Long): DiaperEntry?

    @Query("SELECT * FROM diapers ORDER BY timestamp DESC")
    suspend fun getAll(): List<DiaperEntry>

    @Query("DELETE FROM diapers WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM diapers")
    suspend fun deleteAll()

    @Query("SELECT * FROM diapers ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<DiaperEntry>>
}
