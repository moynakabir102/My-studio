package com.example.data

import kotlinx.coroutines.flow.Flow

class ActivityRepository(private val dao: ActivityDao) {
    val allEntries: Flow<List<ActivityEntry>> = dao.getAllEntries()

    fun getEntriesByCategory(categoryId: String): Flow<List<ActivityEntry>> =
        dao.getEntriesByCategory(categoryId)

    suspend fun insert(entry: ActivityEntry): Long = dao.insertEntry(entry)

    suspend fun insertAll(entries: List<ActivityEntry>) = dao.insertEntries(entries)

    suspend fun deleteById(id: Long) = dao.deleteById(id)

    suspend fun clearAll() = dao.clearAll()
}
