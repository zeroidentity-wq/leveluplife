package com.example.leveluplife.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.leveluplife.data.db.AppDatabase
import com.example.leveluplife.data.model.Achievement
import com.example.leveluplife.data.model.Achievements
import com.example.leveluplife.data.model.GameBalance
import com.example.leveluplife.data.model.UserStats
import com.example.leveluplife.data.prefs.AchievementsPreferences
import com.example.leveluplife.data.prefs.UserStatsPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class StatsData(
    val totalCompleted: Int = 0,
    val totalXpEarned: Int = 0,
    val categoryBreakdown: Map<String, Int> = emptyMap(),
    val recentHistory: List<com.example.leveluplife.data.db.TaskHistoryEntity> = emptyList(),
    val userStats: UserStats = UserStats(),
    val unlockedAchievements: Set<String> = emptySet()
)

data class DailyXpEntry(val dateStr: String, val xp: Int)

class StatisticsViewModel(application: Application) : AndroidViewModel(application) {

    private val taskHistoryDao = AppDatabase.getInstance(application).taskHistoryDao()
    private val taskDao        = AppDatabase.getInstance(application).taskDao()
    private val userPrefs      = UserStatsPreferences(application)
    private val achievPrefs    = AchievementsPreferences(application)

    private val _statsData = MutableStateFlow<StatsData?>(null)
    val statsData: StateFlow<StatsData?> = _statsData.asStateFlow()

    private val _activeTasks = MutableStateFlow(listOf<com.example.leveluplife.data.db.TaskEntity>())
    val activeTasks: StateFlow<List<com.example.leveluplife.data.db.TaskEntity>> = _activeTasks.asStateFlow()

    private val _dailyXpData = MutableStateFlow<List<DailyXpEntry>>(emptyList())
    val dailyXpData: StateFlow<List<DailyXpEntry>> = _dailyXpData.asStateFlow()

    fun refresh() {
        viewModelScope.launch(Dispatchers.IO) {
            val totalCompleted = taskHistoryDao.getTotalCompleted()
            val totalXp        = taskHistoryDao.getTotalXpEarned() ?: 0
            val breakdown      = taskHistoryDao.getCategoryBreakdown()
                .associate { it.category to it.count }
            val recent         = taskHistoryDao.getRecentHistory()
            val userStats      = userPrefs.loadUserStats()
            val unlocked       = achievPrefs.getUnlocked()

            withContext(Dispatchers.Main) {
                _statsData.value = StatsData(
                    totalCompleted       = totalCompleted,
                    totalXpEarned        = totalXp,
                    categoryBreakdown    = breakdown,
                    recentHistory        = recent,
                    userStats            = userStats,
                    unlockedAchievements = unlocked
                )
            }

            loadDailyXpDataInternal()
        }
    }

    fun loadActiveTasks() {
        viewModelScope.launch {
            taskDao.getAllTasksFlow().collect { tasks ->
                _activeTasks.value = tasks
            }
        }
    }

    private suspend fun loadDailyXpDataInternal() {
        val from    = System.currentTimeMillis() - 365L * GameBalance.MS_PER_DAY
        val history = taskHistoryDao.getHistorySince(from)
        val fmt     = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        val grouped = history
            .groupBy { fmt.format(Date(it.completedAt)) }
            .map { (date, entries) -> DailyXpEntry(date, entries.sumOf { it.xpEarned }) }
            .sortedBy { it.dateStr }

        withContext(Dispatchers.Main) {
            _dailyXpData.value = grouped
        }
    }

    fun allAchievements(unlocked: Set<String>): List<Pair<Achievement, Boolean>> =
        Achievements.ALL.map { it to (it.id in unlocked) }
}
