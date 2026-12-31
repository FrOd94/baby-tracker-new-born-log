package com.example.babytracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: FeedEntry): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<FeedEntry>)

    @Update
    suspend fun update(entry: FeedEntry)

    @Query("UPDATE feeds SET amountMl = :amountMl WHERE id = :id")
    suspend fun updateAmount(id: Long, amountMl: Int)

    @Query("UPDATE feeds SET timestamp = :timestamp WHERE id = :id")
    suspend fun updateTimestamp(id: Long, timestamp: Long)

    @Query("SELECT * FROM feeds WHERE id = :id")
    suspend fun getById(id: Long): FeedEntry?

    @Query("SELECT * FROM feeds ORDER BY timestamp DESC")
    suspend fun getAll(): List<FeedEntry>

    @Query("DELETE FROM feeds WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM feeds")
    suspend fun deleteAll()

    @Query("SELECT * FROM feeds ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<FeedEntry>>
}
