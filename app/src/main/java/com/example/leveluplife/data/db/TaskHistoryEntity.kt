package com.example.leveluplife.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "task_history")
data class TaskHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val xpEarned: Int,
    val completedAt: Long = System.currentTimeMillis()
)
