package com.example.leveluplife.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val deadlineTimestamp: Long?,
    val isCompleted: Boolean = false,
    val difficulty: String = "NORMAL",
    val createdAt: Long = System.currentTimeMillis(),
    val repeatIntervalDays: Int? = null
)
