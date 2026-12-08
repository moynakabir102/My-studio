package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activity_entries")
data class ActivityEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val categoryId: String,
    val label: String,
    val value: Double,
    val location: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
