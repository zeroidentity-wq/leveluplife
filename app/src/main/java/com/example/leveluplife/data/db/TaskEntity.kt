package com.example.leveluplife.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.leveluplife.data.model.TaskCategory
import com.example.leveluplife.data.model.TaskDifficulty
import com.example.leveluplife.data.model.TaskPriority

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: TaskCategory,
    val deadlineTimestamp: Long?,
    val isCompleted: Boolean = false,
    val difficulty: TaskDifficulty = TaskDifficulty.NORMAL,
    val createdAt: Long = System.currentTimeMillis(),
    val repeatIntervalDays: Int? = null,
    // v4 additions
    val description: String? = null,
    val priority: TaskPriority = TaskPriority.NORMAL,
    val subTasks: String? = null,           // JSON: [{"title":"...","done":false},...]
    val repeatDaysOfWeek: String? = null,  // comma-separated: "2,4" = Mon,Wed
    val repeatMonthlyDay: Int? = null      // day of month: 1..31
)
