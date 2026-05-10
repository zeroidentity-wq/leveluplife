package com.example.leveluplife.data.db

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

data class CategoryCount(
    @ColumnInfo(name = "category") val category: String,
    @ColumnInfo(name = "count")    val count: Int
)

@Dao
interface TaskHistoryDao {

    @Insert
    suspend fun insertHistory(entry: TaskHistoryEntity)

    @Query("SELECT COUNT(*) FROM task_history")
    suspend fun getTotalCompleted(): Int

    @Query("SELECT SUM(xpEarned) FROM task_history")
    suspend fun getTotalXpEarned(): Int?

    @Query("SELECT category, COUNT(*) as count FROM task_history GROUP BY category")
    suspend fun getCategoryBreakdown(): List<CategoryCount>

    @Query("SELECT * FROM task_history ORDER BY completedAt DESC LIMIT :limit")
    suspend fun getRecentHistory(limit: Int = 10): List<TaskHistoryEntity>

    @Query("SELECT * FROM task_history WHERE completedAt >= :from ORDER BY completedAt ASC")
    suspend fun getHistorySince(from: Long): List<TaskHistoryEntity>

    @Query("SELECT * FROM task_history ORDER BY completedAt DESC")
    suspend fun getAllHistory(): List<TaskHistoryEntity>
}
