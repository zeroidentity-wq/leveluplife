package com.example.leveluplife.data.db

import androidx.room.TypeConverter
import com.example.leveluplife.data.model.TaskCategory
import com.example.leveluplife.data.model.TaskDifficulty
import com.example.leveluplife.data.model.TaskPriority

class TaskConverters {

    @TypeConverter
    fun toCategory(value: String): TaskCategory =
        TaskCategory.entries.find { it.name == value } ?: TaskCategory.OTHER

    @TypeConverter
    fun fromCategory(category: TaskCategory): String = category.name

    @TypeConverter
    fun toDifficulty(value: String): TaskDifficulty =
        TaskDifficulty.entries.find { it.name == value } ?: TaskDifficulty.NORMAL

    @TypeConverter
    fun fromDifficulty(difficulty: TaskDifficulty): String = difficulty.name

    @TypeConverter
    fun toPriority(value: String): TaskPriority =
        TaskPriority.entries.find { it.name == value } ?: TaskPriority.NORMAL

    @TypeConverter
    fun fromPriority(priority: TaskPriority): String = priority.name
}
