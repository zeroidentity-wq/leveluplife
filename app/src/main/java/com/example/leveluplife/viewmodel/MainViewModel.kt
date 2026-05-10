package com.example.leveluplife.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.leveluplife.data.db.AppDatabase
import com.example.leveluplife.data.db.TaskEntity
import com.example.leveluplife.data.db.TaskHistoryEntity
import com.example.leveluplife.data.model.Achievement
import com.example.leveluplife.data.model.Achievements
import com.example.leveluplife.data.model.GameBalance
import com.example.leveluplife.data.model.GamificationRules
import com.example.leveluplife.data.model.PenaltyInfo
import com.example.leveluplife.data.model.RewardCalculator
import com.example.leveluplife.data.model.StreakCalculator
import com.example.leveluplife.data.model.SubTaskSerializer
import com.example.leveluplife.data.model.TaskCategory
import com.example.leveluplife.data.model.TaskDifficulty
import com.example.leveluplife.data.model.TaskPriority
import com.example.leveluplife.data.model.UserStats
import com.example.leveluplife.data.prefs.AchievementsPreferences
import com.example.leveluplife.data.prefs.UserStatsPreferences
import com.example.leveluplife.notifications.NotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class SortOrder(val label: String) {
    BY_PRIORITY("Prioritate"),
    BY_DEADLINE("Deadline"),
    BY_XP("XP"),
    BY_CATEGORY("Categorie"),
    BY_CREATION("Adaugare")
}

data class MainUiState(
    val tasks: List<TaskEntity> = emptyList(),
    val userStats: UserStats = UserStats(),
    val isLoading: Boolean = true,
    val pendingPenalty: PenaltyInfo? = null,
    val pendingLevelUps: List<Int> = emptyList(),
    val pendingHpRegen: Int? = null,
    val pendingAchievements: List<Achievement> = emptyList(),
    val categoryFilter: TaskCategory? = null,
    val sortOrder: SortOrder = SortOrder.BY_PRIORITY,
    val searchQuery: String = "",
    val importResult: ImportResult? = null
)

sealed class ImportResult {
    data class Success(val tasksRestored: Int) : ImportResult()
    data class Error(val msg: String) : ImportResult()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val taskDao        = AppDatabase.getInstance(application).taskDao()
    private val taskHistoryDao = AppDatabase.getInstance(application).taskHistoryDao()
    private val userPrefs      = UserStatsPreferences(application)
    private val achievPrefs    = AchievementsPreferences(application)

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _categoryFilter = MutableStateFlow<TaskCategory?>(null)
    private val _sortOrder      = MutableStateFlow(SortOrder.BY_PRIORITY)
    private val _searchQuery    = MutableStateFlow("")

    init {
        loadUserStats()
        observeTasks()
        runCatchUpPenaltyCheck()
        scheduleAutoBackupIfNeeded()
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Initializare
    // ─────────────────────────────────────────────────────────────────────────

    private fun loadUserStats() {
        val stats = userPrefs.loadUserStats()
        val fixedMaxHp = GamificationRules.computeMaxHp(stats.level, stats.health)
        val corrected = if (fixedMaxHp != stats.maxHp) stats.copy(maxHp = fixedMaxHp) else stats
        if (fixedMaxHp != stats.maxHp) userPrefs.saveUserStats(corrected)
        _uiState.update { it.copy(userStats = corrected) }
    }

    private fun observeTasks() {
        viewModelScope.launch {
            combine(
                taskDao.getAllTasksFlow(),
                _categoryFilter,
                _sortOrder,
                _searchQuery
            ) { tasks, filter, sort, query ->
                var list = tasks
                if (filter != null) list = list.filter { it.category == filter }
                if (query.isNotBlank()) {
                    val q = query.lowercase()
                    list = list.filter {
                        it.title.lowercase().contains(q) ||
                        it.description?.lowercase()?.contains(q) == true
                    }
                }
                val (done, active) = list.partition { it.isCompleted }
                val sorted = when (sort) {
                    SortOrder.BY_PRIORITY -> active.sortedWith(
                        compareByDescending<TaskEntity> { it.priority.ordinal }
                            .thenBy { it.deadlineTimestamp == null }
                            .thenBy { it.deadlineTimestamp }
                    )
                    SortOrder.BY_DEADLINE -> active.sortedWith(
                        compareBy<TaskEntity> { it.deadlineTimestamp == null }
                            .thenBy { it.deadlineTimestamp }
                    )
                    SortOrder.BY_XP -> active.sortedByDescending {
                        (it.category.xpReward * it.difficulty.multiplier).toInt()
                    }
                    SortOrder.BY_CATEGORY -> active.sortedBy { it.category.ordinal }
                    SortOrder.BY_CREATION -> active.sortedBy { it.createdAt }
                }
                sorted + done
            }.collect { filtered ->
                _uiState.update { it.copy(tasks = filtered, isLoading = false) }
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
                    val hpLost       = expiredTasks.size * GameBalance.HP_PENALTY_PER_MISSED_TASK
                    val currentStats = _uiState.value.userStats
                    val updatedStats = currentStats.copy(hp = maxOf(0, currentStats.hp - hpLost))
                    userPrefs.saveUserStats(updatedStats)
                    withContext(Dispatchers.Main) {
                        _uiState.update {
                            it.copy(userStats = updatedStats, pendingPenalty = PenaltyInfo(hpLost, expiredTasks.size))
                        }
                    }
                } else {
                    val daysElapsed = ((now - lastLogin) / GameBalance.MS_PER_DAY).toInt()
                    if (daysElapsed > 0) {
                        val currentStats = _uiState.value.userStats
                        val hpGained     = minOf(
                            daysElapsed * GameBalance.HP_REGEN_PER_DAY,
                            currentStats.maxHp - currentStats.hp
                        )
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

    private fun scheduleAutoBackupIfNeeded() {
        viewModelScope.launch(Dispatchers.IO) {
            val lastBackup = userPrefs.getLastBackupTimestamp()
            if (System.currentTimeMillis() - lastBackup < GameBalance.MS_PER_DAY) return@launch

            val stats   = userPrefs.loadUserStats()
            val history = taskHistoryDao.getAllHistory()
            val active  = taskDao.getAllTasksOnce()

            performAutoBackup(stats, history, active)
            userPrefs.saveLastBackupTimestamp(System.currentTimeMillis())
        }
    }

    private fun performAutoBackup(
        stats: UserStats,
        history: List<TaskHistoryEntity>,
        active: List<TaskEntity>
    ) {
        val ctx  = getApplication<Application>()
        val dir  = File(ctx.getExternalFilesDir(null), "LevelUPLife_Backups")
        dir.mkdirs()

        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val file    = File(dir, "backup_$dateStr.json")
        if (file.exists()) return

        file.writeText(buildBackupJson(stats, history, active))

        dir.listFiles()
            ?.filter { it.name.startsWith("backup_") && it.name.endsWith(".json") }
            ?.sortedByDescending { it.name }
            ?.drop(7)
            ?.forEach { it.delete() }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Actiuni utilizator
    // ─────────────────────────────────────────────────────────────────────────

    fun completeTask(task: TaskEntity) {
        if (task.isCompleted) return
        viewModelScope.launch(Dispatchers.IO) {
            taskDao.updateTask(task.copy(isCompleted = true))

            val reward       = RewardCalculator.apply(_uiState.value.userStats, task.category, task.difficulty)
            val updatedStats = applyStreak(reward.updatedStats)
            userPrefs.saveUserStats(updatedStats)

            taskHistoryDao.insertHistory(
                TaskHistoryEntity(title = task.title, category = task.category.name, xpEarned = reward.xpEarned)
            )

            val levelsGained = if (updatedStats.level > _uiState.value.userStats.level)
                (_uiState.value.userStats.level + 1..updatedStats.level).toList()
            else emptyList()

            val newAchievements = checkAchievements(updatedStats, task.difficulty)

            if (task.deadlineTimestamp != null) {
                NotificationHelper.cancelDeadlineReminder(getApplication(), task.id)
            }

            withContext(Dispatchers.Main) {
                _uiState.update {
                    it.copy(
                        userStats           = updatedStats,
                        pendingLevelUps     = it.pendingLevelUps + levelsGained,
                        pendingAchievements = it.pendingAchievements + newAchievements
                    )
                }
            }

            delay(2_000)

            if (task.repeatIntervalDays != null || task.repeatDaysOfWeek != null || task.repeatMonthlyDay != null) {
                val nextDeadline = computeNextDeadline(task)
                val newTask = task.copy(
                    id                = 0,
                    isCompleted       = false,
                    createdAt         = System.currentTimeMillis(),
                    deadlineTimestamp = nextDeadline
                )
                val newId = taskDao.insertTaskReturningId(newTask)
                if (nextDeadline != null) {
                    NotificationHelper.scheduleDeadlineReminder(
                        getApplication(), newId, task.title, nextDeadline, task.category, task.difficulty
                    )
                }
            }
            taskDao.deleteTask(task)
        }
    }

    fun addTask(entity: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val id = taskDao.insertTaskReturningId(
                entity.copy(id = 0, createdAt = System.currentTimeMillis())
            )
            if (entity.deadlineTimestamp != null) {
                NotificationHelper.scheduleDeadlineReminder(
                    getApplication(), id, entity.title, entity.deadlineTimestamp, entity.category, entity.difficulty
                )
            }
        }
    }

    fun updateTask(original: TaskEntity, updated: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val saved = updated.copy(id = original.id, createdAt = original.createdAt)
            taskDao.updateTask(saved)
            if (original.deadlineTimestamp != null) {
                NotificationHelper.cancelDeadlineReminder(getApplication(), original.id)
            }
            if (saved.deadlineTimestamp != null) {
                NotificationHelper.scheduleDeadlineReminder(
                    getApplication(), saved.id, saved.title, saved.deadlineTimestamp, saved.category, saved.difficulty
                )
            }
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            if (task.deadlineTimestamp != null) {
                NotificationHelper.cancelDeadlineReminder(getApplication(), task.id)
            }
            taskDao.deleteTask(task)
        }
    }

    fun snoozeTask(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val newDeadline = (task.deadlineTimestamp ?: System.currentTimeMillis()) + GameBalance.MS_PER_DAY
            if (task.deadlineTimestamp != null) {
                NotificationHelper.cancelDeadlineReminder(getApplication(), task.id)
            }
            taskDao.updateTask(task.copy(deadlineTimestamp = newDeadline))
            NotificationHelper.scheduleDeadlineReminder(
                getApplication(), task.id, task.title, newDeadline, task.category, task.difficulty
            )
        }
    }

    fun toggleSubTask(task: TaskEntity, subTaskIndex: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val subs = SubTaskSerializer.fromJson(task.subTasks).toMutableList()
            if (subTaskIndex in subs.indices) {
                subs[subTaskIndex] = subs[subTaskIndex].copy(done = !subs[subTaskIndex].done)
                taskDao.updateTask(task.copy(subTasks = SubTaskSerializer.toJson(subs)))
            }
        }
    }

    fun setFilter(category: TaskCategory?) {
        _categoryFilter.value = category
        _uiState.update { it.copy(categoryFilter = category) }
    }

    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order
        _uiState.update { it.copy(sortOrder = order) }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun importBackup(jsonString: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val root    = JSONObject(jsonString)
                val statsJs = root.getJSONObject("userStats")
                val stats   = UserStats(
                    level        = statsJs.getInt("level"),
                    currentXp    = statsJs.getInt("currentXp"),
                    maxXp        = statsJs.getInt("maxXp"),
                    hp           = statsJs.getInt("hp"),
                    maxHp        = statsJs.getInt("maxHp"),
                    intelligence = statsJs.optInt("intelligence", 10),
                    strength     = statsJs.optInt("strength", 10),
                    health       = statsJs.optInt("health", 10),
                    currentStreak   = statsJs.optInt("currentStreak", 0),
                    lastStreakDate   = statsJs.optString("lastStreakDate", ""),
                    bestStreak      = statsJs.optInt("bestStreak", 0)
                )
                userPrefs.saveUserStats(stats)

                val tasksArr = root.optJSONArray("activeTasks") ?: JSONArray()
                var count = 0
                for (i in 0 until tasksArr.length()) {
                    val t = tasksArr.getJSONObject(i)
                    val cat  = TaskCategory.entries.find { it.name == t.optString("category") } ?: TaskCategory.OTHER
                    val diff = TaskDifficulty.entries.find { it.name == t.optString("difficulty") } ?: TaskDifficulty.NORMAL
                    val pri  = TaskPriority.entries.find { it.name == t.optString("priority") } ?: TaskPriority.NORMAL
                    taskDao.insertTask(
                        TaskEntity(
                            title              = t.getString("title"),
                            category           = cat,
                            difficulty         = diff,
                            priority           = pri,
                            deadlineTimestamp  = t.optLong("deadline").takeIf { it > 0 },
                            repeatIntervalDays = t.optInt("repeatIntervalDays", 0).takeIf { it > 0 },
                            description        = t.optString("description").ifBlank { null },
                            subTasks           = t.optString("subTasks").ifBlank { null }
                        )
                    )
                    count++
                }

                withContext(Dispatchers.Main) {
                    loadUserStats()
                    _uiState.update { it.copy(importResult = ImportResult.Success(count)) }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _uiState.update { it.copy(importResult = ImportResult.Error(e.message ?: "Eroare necunoscuta")) }
                }
            }
        }
    }

    fun dismissImportResult() { _uiState.update { it.copy(importResult = null) } }
    fun dismissPenalty()      { _uiState.update { it.copy(pendingPenalty = null) } }
    fun dismissLevelUp()      { _uiState.update { it.copy(pendingLevelUps = it.pendingLevelUps.drop(1)) } }
    fun dismissHpRegen()      { _uiState.update { it.copy(pendingHpRegen = null) } }
    fun dismissAchievement()  { _uiState.update { it.copy(pendingAchievements = it.pendingAchievements.drop(1)) } }

    // ─────────────────────────────────────────────────────────────────────────
    // Helpers private
    // ─────────────────────────────────────────────────────────────────────────

    private fun applyStreak(stats: UserStats): UserStats {
        val fmt       = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val today     = fmt.format(Date())
        val yesterday = fmt.format(Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -1) }.time)
        val newStreak = StreakCalculator.compute(stats.currentStreak, stats.lastStreakDate, today, yesterday)
        return stats.copy(
            currentStreak  = newStreak,
            lastStreakDate = today,
            bestStreak     = maxOf(stats.bestStreak, newStreak)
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

    private fun computeNextDeadline(task: TaskEntity): Long? {
        val base = task.deadlineTimestamp ?: System.currentTimeMillis()
        return when {
            task.repeatIntervalDays != null ->
                base + task.repeatIntervalDays * GameBalance.MS_PER_DAY

            task.repeatDaysOfWeek != null -> {
                val targetDays = task.repeatDaysOfWeek.split(",").mapNotNull { it.trim().toIntOrNull() }
                if (targetDays.isEmpty()) return null
                val cal = Calendar.getInstance().apply { timeInMillis = base + GameBalance.MS_PER_DAY }
                repeat(7) {
                    if (cal.get(Calendar.DAY_OF_WEEK) in targetDays) return cal.timeInMillis
                    cal.add(Calendar.DAY_OF_MONTH, 1)
                }
                null
            }

            task.repeatMonthlyDay != null -> {
                val cal = Calendar.getInstance().apply { timeInMillis = base }
                cal.add(Calendar.MONTH, 1)
                cal.set(Calendar.DAY_OF_MONTH, minOf(task.repeatMonthlyDay, cal.getActualMaximum(Calendar.DAY_OF_MONTH)))
                cal.set(Calendar.HOUR_OF_DAY, 23); cal.set(Calendar.MINUTE, 59); cal.set(Calendar.SECOND, 59)
                cal.timeInMillis
            }

            else -> null
        }
    }

    private fun buildBackupJson(
        stats: UserStats,
        history: List<TaskHistoryEntity>,
        active: List<TaskEntity>
    ): String {
        val ts = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
        return JSONObject().apply {
            put("exportDate", ts)
            put("userStats", JSONObject().apply {
                put("level",         stats.level)
                put("currentXp",     stats.currentXp)
                put("maxXp",         stats.maxXp)
                put("hp",            stats.hp)
                put("maxHp",         stats.maxHp)
                put("intelligence",  stats.intelligence)
                put("strength",      stats.strength)
                put("health",        stats.health)
                put("currentStreak", stats.currentStreak)
                put("lastStreakDate",stats.lastStreakDate)
                put("bestStreak",    stats.bestStreak)
            })
            put("taskHistory", JSONArray().apply {
                history.forEach { h ->
                    put(JSONObject().apply {
                        put("title",       h.title)
                        put("category",    h.category)
                        put("xpEarned",    h.xpEarned)
                        put("completedAt", h.completedAt)
                    })
                }
            })
            put("activeTasks", JSONArray().apply {
                active.forEach { t ->
                    put(JSONObject().apply {
                        put("title",             t.title)
                        put("category",          t.category.name)
                        put("difficulty",        t.difficulty.name)
                        put("priority",          t.priority.name)
                        put("deadline",          t.deadlineTimestamp)
                        put("repeatIntervalDays",t.repeatIntervalDays)
                        put("description",       t.description ?: "")
                        put("subTasks",          t.subTasks ?: "")
                    })
                }
            })
        }.toString(2)
    }

    // Quest templates predefinite
    val questTemplates: List<TaskEntity> = listOf(
        TaskEntity(title = "Workout matinal", category = TaskCategory.SPORT, difficulty = TaskDifficulty.HARD, repeatIntervalDays = 1, deadlineTimestamp = null),
        TaskEntity(title = "Citit 30 min", category = TaskCategory.LEARNING, difficulty = TaskDifficulty.NORMAL, repeatIntervalDays = 1, deadlineTimestamp = null),
        TaskEntity(title = "Meditatie 10 min", category = TaskCategory.HEALTH, difficulty = TaskDifficulty.EASY, repeatIntervalDays = 1, deadlineTimestamp = null),
        TaskEntity(title = "Pomodoro 25 min", category = TaskCategory.WORK, difficulty = TaskDifficulty.NORMAL, deadlineTimestamp = null),
        TaskEntity(title = "Jurnal zilnic", category = TaskCategory.CREATIVE, difficulty = TaskDifficulty.EASY, repeatIntervalDays = 1, deadlineTimestamp = null),
        TaskEntity(title = "8 pahare de apa", category = TaskCategory.HEALTH, difficulty = TaskDifficulty.EASY, repeatIntervalDays = 1, deadlineTimestamp = null),
        TaskEntity(title = "No social media 1h", category = TaskCategory.OTHER, difficulty = TaskDifficulty.HARD, deadlineTimestamp = null),
        TaskEntity(title = "Stretching matinal", category = TaskCategory.SPORT, difficulty = TaskDifficulty.EASY, repeatIntervalDays = 1, deadlineTimestamp = null)
    )
}
