package com.example.leveluplife.notifications

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.leveluplife.R
import com.example.leveluplife.data.db.AppDatabase
import com.example.leveluplife.data.db.TaskHistoryEntity
import com.example.leveluplife.data.model.RewardCalculator
import com.example.leveluplife.data.model.StreakCalculator
import com.example.leveluplife.data.model.UserStats
import com.example.leveluplife.data.prefs.UserStatsPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class QuickCompleteReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId  = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, -1)
        if (taskId == -1L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db   = AppDatabase.getInstance(context)
                val task = db.taskDao().getTaskById(taskId) ?: return@launch
                if (task.isCompleted) return@launch

                db.taskDao().updateTask(task.copy(isCompleted = true))

                val userPrefs    = UserStatsPreferences(context)
                val stats        = userPrefs.loadUserStats()
                val reward       = RewardCalculator.apply(stats, task.category, task.difficulty)
                val updatedStats = applyStreak(reward.updatedStats)
                userPrefs.saveUserStats(updatedStats)

                db.taskHistoryDao().insertHistory(
                    TaskHistoryEntity(
                        title    = task.title,
                        category = task.category.name,
                        xpEarned = reward.xpEarned
                    )
                )

                if (task.deadlineTimestamp != null) {
                    NotificationHelper.cancelDeadlineReminder(context, taskId)
                }

                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (notifId != -1) nm.cancel(notifId)

                val confirmNotif = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_DEADLINE)
                    .setSmallIcon(R.drawable.ic_stat_notify)
                    .setContentTitle("QUEST COMPLET!")
                    .setContentText("\"${task.title}\"  +${reward.xpEarned} XP castigat!")
                    .setAutoCancel(true)
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .build()
                nm.notify((taskId % Int.MAX_VALUE).toInt() + 2_000_000, confirmNotif)

            } finally {
                pendingResult.finish()
            }
        }
    }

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

    companion object {
        const val EXTRA_TASK_ID  = "task_id"
        const val EXTRA_NOTIF_ID = "notif_id"
    }
}
