package com.example.leveluplife.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.leveluplife.data.db.AppDatabase
import com.example.leveluplife.data.db.TaskEntity
import com.example.leveluplife.data.db.TaskHistoryEntity
import com.example.leveluplife.data.model.Achievement
import com.example.leveluplife.data.model.Achievements
import com.example.leveluplife.data.model.PenaltyInfo
import com.example.leveluplife.data.model.StatType
import com.example.leveluplife.data.model.TaskCategory
import com.example.leveluplife.data.model.TaskDifficulty
import com.example.leveluplife.data.model.UserStats
import com.example.leveluplife.data.prefs.AchievementsPreferences
import com.example.leveluplife.data.prefs.UserStatsPreferences
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class MainUiState(
    val tasks: List<TaskEntity> = emptyList(),
    val userStats: UserStats = UserStats(),
    val isLoading: Boolean = true,
    val pendingPenalty: PenaltyInfo? = null,
    val pendingLevelUps: List<Int> = emptyList(),
    val pendingHpRegen: Int? = null,
    val pendingAchievements: List<Achievement> = emptyList(),
    val categoryFilter: TaskCategory? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val taskDao        = AppDatabase.getInstance(application).taskDao()
    private val taskHistoryDao = AppDatabase.getInstance(application).taskHistoryDao()
    private val userPrefs      = UserStatsPreferences(application)
    private val achievPrefs    = AchievementsPreferences(application)

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _categoryFilter = MutableStateFlow<TaskCategory?>(null)

    init {
        loadUserStats()
        observeTasks()
        runCatchUpPenaltyCheck()
    }

    // -------------------------------------------------------------------------
    // Initializare
    // -------------------------------------------------------------------------

    private fun loadUserStats() {
        val stats = userPrefs.loadUserStats()
        val fixedMaxHp = computeMaxHp(stats.level, stats.health)
        val corrected = if (fixedMaxHp != stats.maxHp) stats.copy(maxHp = fixedMaxHp) else stats
        if (fixedMaxHp != stats.maxHp) userPrefs.saveUserStats(corrected)
        _uiState.update { it.copy(userStats = corrected) }
    }

    private fun observeTasks() {
        viewModelScope.launch {
            combine(taskDao.getAllTasksFlow(), _categoryFilter) { tasks, filter ->
                if (filter == null) tasks else tasks.filter { it.category == filter.name }
            }.collect { filteredTasks ->
                _uiState.update { it.copy(tasks = filteredTasks, isLoading = false) }
            }
        }
    }

    private fun runCatchUpPenaltyCheck() {
        viewModelScope.launch(Dispatchers.IO) {
            val now       = System.currentTimeMillis()
            val lastLogin = userPrefs.getLastLoginTimestamp()

            if (lastLogin > 0L) {
                val expiredTasks = taskDao.getExpiredTasksBetween(from = lastLogin, to = now)

                if (expiredTasks.isNotEmpty()) {
                    val hpLost = expiredTasks.size * HP_PENALTY_PER_MISSED_TASK
                    val currentStats = _uiState.value.userStats
                    val updatedStats = currentStats.copy(hp = maxOf(0, currentStats.hp - hpLost))
                    userPrefs.saveUserStats(updatedStats)
                    withContext(Dispatchers.Main) {
                        _uiState.update {
                            it.copy(userStats = updatedStats, pendingPenalty = PenaltyInfo(hpLost, expiredTasks.size))
                        }
                    }
                } else {
                    val daysElapsed = ((now - lastLogin) / MS_PER_DAY).toInt()
                    if (daysElapsed > 0) {
                        val currentStats = _uiState.value.userStats
                        val hpGained = minOf(daysElapsed * HP_REGEN_PER_DAY, currentStats.maxHp - currentStats.hp)
                        if (hpGained > 0) {
                            val updatedStats = currentStats.copy(hp = currentStats.hp + hpGained)
                            userPrefs.saveUserStats(updatedStats)
                            withContext(Dispatchers.Main) {
                                _uiState.update { it.copy(userStats = updatedStats, pendingHpRegen = hpGained) }
                            }
                        }
                    }
                }
            }

            userPrefs.saveLastLoginTimestamp(now)
        }
    }

    // -------------------------------------------------------------------------
    // Actiuni utilizator
    // -------------------------------------------------------------------------

    fun completeTask(task: TaskEntity) {
        if (task.isCompleted) return
        viewModelScope.launch(Dispatchers.IO) {
            taskDao.updateTask(task.copy(isCompleted = true))

            val category   = TaskCategory.entries.find { it.name == task.category } ?: TaskCategory.OTHER
            val difficulty = TaskDifficulty.entries.find { it.name == task.difficulty } ?: TaskDifficulty.NORMAL
            val xpEarned   = (category.xpReward * difficulty.multiplier).roundToInt()

            val currentStats = _uiState.value.userStats
            val withReward   = applyReward(currentStats, category, xpEarned)

            // G1: Streak
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val today      = dateFormat.format(Date())
            val yesterday  = dateFormat.format(
                Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -1) }.time
            )
            val newStreak = when (currentStats.lastStreakDate) {
                today     -> currentStats.currentStreak
                yesterday -> currentStats.currentStreak + 1
                else      -> 1
            }
            val newBestStreak = maxOf(withReward.bestStreak, newStreak)
            val updatedStats  = withReward.copy(
                currentStreak = newStreak,
                lastStreakDate = today,
                bestStreak    = newBestStreak
            )
            userPrefs.saveUserStats(updatedStats)

            // A1: Salveaza in istoricul de completari
            taskHistoryDao.insertHistory(
                TaskHistoryEntity(title = task.title, category = task.category, xpEarned = xpEarned)
            )

            val levelsGained = if (updatedStats.level > currentStats.level)
                (currentStats.level + 1..updatedStats.level).toList()
            else emptyList()

            // G5: Verifica achievements
            val newAchievements = checkAchievements(updatedStats, difficulty)

            withContext(Dispatchers.Main) {
                _uiState.update {
                    it.copy(
                        userStats           = updatedStats,
                        pendingLevelUps     = it.pendingLevelUps + levelsGained,
                        pendingAchievements = it.pendingAchievements + newAchievements
                    )
                }
            }

            // Auto-delete dupa 2s
            delay(2_000)

            // G3: Recurent
            if (task.repeatIntervalDays != null) {
                val baseDeadline = task.deadlineTimestamp ?: System.currentTimeMillis()
                taskDao.insertTask(
                    task.copy(
                        id = 0,
                        isCompleted = false,
                        createdAt = System.currentTimeMillis(),
                        deadlineTimestamp = baseDeadline + task.repeatIntervalDays * MS_PER_DAY
                    )
                )
            }
            taskDao.deleteTask(task)
        }
    }

    fun addTask(
        title: String,
        category: TaskCategory,
        deadlineTimestamp: Long?,
        difficulty: TaskDifficulty = TaskDifficulty.NORMAL,
        repeatIntervalDays: Int? = null
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            taskDao.insertTask(
                TaskEntity(
                    title = title,
                    category = category.name,
                    deadlineTimestamp = deadlineTimestamp,
                    difficulty = difficulty.name,
                    repeatIntervalDays = repeatIntervalDays
                )
            )
        }
    }

    fun editTask(
        task: TaskEntity,
        title: String,
        category: TaskCategory,
        deadline: Long?,
        difficulty: TaskDifficulty,
        repeatIntervalDays: Int?
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            taskDao.updateTask(
                task.copy(
                    title = title,
                    category = category.name,
                    deadlineTimestamp = deadline,
                    difficulty = difficulty.name,
                    repeatIntervalDays = repeatIntervalDays
                )
            )
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) { taskDao.deleteTask(task) }
    }

    fun setFilter(category: TaskCategory?) {
        _categoryFilter.value = category
        _uiState.update { it.copy(categoryFilter = category) }
    }

    fun dismissPenalty()     { _uiState.update { it.copy(pendingPenalty = null) } }
    fun dismissLevelUp()     { _uiState.update { it.copy(pendingLevelUps = it.pendingLevelUps.drop(1)) } }
    fun dismissHpRegen()     { _uiState.update { it.copy(pendingHpRegen = null) } }
    fun dismissAchievement() { _uiState.update { it.copy(pendingAchievements = it.pendingAchievements.drop(1)) } }

    // -------------------------------------------------------------------------
    // Gamificare
    // -------------------------------------------------------------------------

    private fun applyReward(stats: UserStats, category: TaskCategory, xpAmount: Int): UserStats {
        var xp    = stats.currentXp + xpAmount
        var level = stats.level
        var maxXp = stats.maxXp

        while (xp >= maxXp) { xp -= maxXp; level++; maxXp = level * 100 }

        val intelligence = stats.intelligence + if (category.statBonus == StatType.INTELLIGENCE) category.statBonusValue else 0
        val strength     = stats.strength     + if (category.statBonus == StatType.STRENGTH)     category.statBonusValue else 0
        val health       = stats.health       + if (category.statBonus == StatType.HEALTH)       category.statBonusValue else 0
        val newMaxHp     = computeMaxHp(level, health)
        val newHp        = minOf(newMaxHp, stats.hp + category.hpRestore)

        return stats.copy(
            level = level, currentXp = xp, maxXp = maxXp,
            intelligence = intelligence, strength = strength, health = health,
            maxHp = newMaxHp, hp = newHp
        )
    }

    private suspend fun checkAchievements(stats: UserStats, difficulty: TaskDifficulty): List<Achievement> {
        val total     = taskHistoryDao.getTotalCompleted()
        val breakdown = taskHistoryDao.getCategoryBreakdown()
        val unlocked  = mutableListOf<Achievement>()

        fun tryUnlock(a: Achievement) { if (achievPrefs.unlock(a.id)) unlocked.add(a) }

        if (total >= 1)  tryUnlock(Achievements.FIRST_QUEST)
        if (total >= 10) tryUnlock(Achievements.VETERAN)
        if (total >= 50) tryUnlock(Achievements.CHAMPION)

        if (stats.level >= 5)  tryUnlock(Achievements.LEVEL_5)
        if (stats.level >= 10) tryUnlock(Achievements.LEVEL_10)

        if (stats.currentStreak >= 3)  tryUnlock(Achievements.STREAK_3)
        if (stats.currentStreak >= 7)  tryUnlock(Achievements.STREAK_7)
        if (stats.currentStreak >= 14) tryUnlock(Achievements.STREAK_14)

        if (difficulty == TaskDifficulty.HARD) tryUnlock(Achievements.HARD_QUEST)

        val completedCategories = breakdown.map { it.category }.toSet()
        if (TaskCategory.entries.all { it.name in completedCategories }) tryUnlock(Achievements.ALL_CATEGORIES)

        return unlocked
    }

    private fun computeMaxHp(level: Int, vitality: Int): Int =
        100 + (level - 1) * 10 + (vitality - 10) * 2

    companion object {
        private const val HP_PENALTY_PER_MISSED_TASK = 10
        private const val HP_REGEN_PER_DAY           = 15
        private const val MS_PER_DAY                 = 86_400_000L
    }
}
