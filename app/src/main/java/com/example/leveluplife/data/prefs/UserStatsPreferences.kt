package com.example.leveluplife.data.prefs

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.leveluplife.data.model.UserStats

class UserStatsPreferences(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "user_stats_secure",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun saveUserStats(stats: UserStats) {
        prefs.edit()
            .putInt(KEY_LEVEL, stats.level)
            .putInt(KEY_CURRENT_XP, stats.currentXp)
            .putInt(KEY_MAX_XP, stats.maxXp)
            .putInt(KEY_HP, stats.hp)
            .putInt(KEY_MAX_HP, stats.maxHp)
            .putInt(KEY_INTELLIGENCE, stats.intelligence)
            .putInt(KEY_STRENGTH, stats.strength)
            .putInt(KEY_HEALTH_STAT, stats.health)
            .putInt(KEY_STREAK, stats.currentStreak)
            .putString(KEY_LAST_STREAK_DATE, stats.lastStreakDate)
            .putInt(KEY_BEST_STREAK, stats.bestStreak)
            .apply()
    }

    fun loadUserStats(): UserStats = UserStats(
        level        = prefs.getInt(KEY_LEVEL, 1),
        currentXp    = prefs.getInt(KEY_CURRENT_XP, 0),
        maxXp        = prefs.getInt(KEY_MAX_XP, 100),
        hp           = prefs.getInt(KEY_HP, 100),
        maxHp        = prefs.getInt(KEY_MAX_HP, 100),
        intelligence = prefs.getInt(KEY_INTELLIGENCE, 10),
        strength     = prefs.getInt(KEY_STRENGTH, 10),
        health       = prefs.getInt(KEY_HEALTH_STAT, 10),
        currentStreak   = prefs.getInt(KEY_STREAK, 0),
        lastStreakDate   = prefs.getString(KEY_LAST_STREAK_DATE, "") ?: "",
        bestStreak      = prefs.getInt(KEY_BEST_STREAK, 0)
    )

    fun saveLastLoginTimestamp(timestamp: Long) {
        prefs.edit().putLong(KEY_LAST_LOGIN, timestamp).apply()
    }

    fun getLastLoginTimestamp(): Long = prefs.getLong(KEY_LAST_LOGIN, 0L)

    fun saveLastBackupTimestamp(timestamp: Long) {
        prefs.edit().putLong(KEY_LAST_BACKUP, timestamp).apply()
    }

    fun getLastBackupTimestamp(): Long = prefs.getLong(KEY_LAST_BACKUP, 0L)

    fun saveDailyReminderTime(hour: Int, minute: Int) {
        prefs.edit()
            .putInt(KEY_REMINDER_HOUR, hour)
            .putInt(KEY_REMINDER_MINUTE, minute)
            .apply()
    }

    fun getDailyReminderTime(): Pair<Int, Int>? {
        val hour = prefs.getInt(KEY_REMINDER_HOUR, -1)
        if (hour == -1) return null
        return hour to prefs.getInt(KEY_REMINDER_MINUTE, 0)
    }

    companion object {
        private const val KEY_LEVEL             = "level"
        private const val KEY_CURRENT_XP        = "current_xp"
        private const val KEY_MAX_XP            = "max_xp"
        private const val KEY_HP                = "hp"
        private const val KEY_MAX_HP            = "max_hp"
        private const val KEY_INTELLIGENCE      = "intelligence"
        private const val KEY_STRENGTH          = "strength"
        private const val KEY_HEALTH_STAT       = "health_stat"
        private const val KEY_STREAK            = "current_streak"
        private const val KEY_LAST_STREAK_DATE  = "last_streak_date"
        private const val KEY_BEST_STREAK       = "best_streak"
        private const val KEY_LAST_LOGIN        = "last_login_ts"
        private const val KEY_LAST_BACKUP       = "last_backup_ts"
        private const val KEY_REMINDER_HOUR     = "reminder_hour"
        private const val KEY_REMINDER_MINUTE   = "reminder_minute"
    }
}
