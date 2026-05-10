package com.example.leveluplife.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.leveluplife.data.db.TaskEntity
import com.example.leveluplife.data.db.TaskHistoryEntity
import com.example.leveluplife.data.model.UserStats
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun buildExportIntent(
    context: Context,
    userStats: UserStats,
    history: List<TaskHistoryEntity>,
    activeTasks: List<TaskEntity>
): Intent {
    val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())

    val json = JSONObject().apply {
        put("exportDate", timestamp)
        put("userStats", JSONObject().apply {
            put("level",         userStats.level)
            put("currentXp",     userStats.currentXp)
            put("maxXp",         userStats.maxXp)
            put("hp",            userStats.hp)
            put("maxHp",         userStats.maxHp)
            put("intelligence",  userStats.intelligence)
            put("strength",      userStats.strength)
            put("health",        userStats.health)
            put("currentStreak", userStats.currentStreak)
            put("lastStreakDate",userStats.lastStreakDate)
            put("bestStreak",    userStats.bestStreak)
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
            activeTasks.forEach { t ->
                put(JSONObject().apply {
                    put("title",             t.title)
                    put("category",          t.category.name)
                    put("difficulty",        t.difficulty.name)
                    put("priority",          t.priority.name)
                    put("deadline",          t.deadlineTimestamp)
                    put("repeatIntervalDays",t.repeatIntervalDays)
                    put("repeatDaysOfWeek",  t.repeatDaysOfWeek ?: "")
                    put("repeatMonthlyDay",  t.repeatMonthlyDay)
                    put("description",       t.description ?: "")
                    put("subTasks",          t.subTasks ?: "")
                })
            }
        })
    }

    val file = File(context.cacheDir, "leveluplife_backup.json")
    file.writeText(json.toString(2))

    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    return Intent(Intent.ACTION_SEND).apply {
        type = "application/json"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "LevelUP Life — Backup $timestamp")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
}
