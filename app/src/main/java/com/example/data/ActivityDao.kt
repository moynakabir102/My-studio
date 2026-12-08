package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activity_entries ORDER BY timestamp DESC")
    fun getAllEntries(): Flow<List<ActivityEntry>>

    @Query("SELECT * FROM activity_entries WHERE categoryId = :catId ORDER BY timestamp DESC")
    fun getEntriesByCategory(catId: String): Flow<List<ActivityEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: ActivityEntry): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntries(entries: List<ActivityEntry>)

    @Query("DELETE FROM activity_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM activity_entries")
    suspend fun clearAll()
}
