package com.example.leveluplife.notifications

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.leveluplife.MainActivity
import com.example.leveluplife.R
import com.example.leveluplife.data.model.TaskCategory
import com.example.leveluplife.data.model.TaskDifficulty
import com.example.leveluplife.data.prefs.UserStatsPreferences
import kotlin.math.roundToInt

class TaskReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val isDaily      = intent.getBooleanExtra(EXTRA_IS_DAILY, false)
        val taskId       = intent.getLongExtra(EXTRA_TASK_ID, 0L)
        val taskTitle    = intent.getStringExtra(EXTRA_TASK_TITLE) ?: "Quest"
        val categoryName = intent.getStringExtra(EXTRA_TASK_CATEGORY) ?: TaskCategory.OTHER.name
        val diffName     = intent.getStringExtra(EXTRA_TASK_DIFFICULTY) ?: TaskDifficulty.NORMAL.name

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val openPi = PendingIntent.getActivity(
            context, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (isDaily) {
            nm.notify(NOTIF_ID_DAILY, buildDailyNotif(context, openPi))
        } else {
            val notifId = (taskId % Int.MAX_VALUE).toInt()
            nm.notify(notifId, buildDeadlineNotif(context, taskId, notifId, taskTitle, categoryName, diffName, openPi))
        }
    }

    private fun buildDeadlineNotif(
        context: Context,
        taskId: Long,
        notifId: Int,
        taskTitle: String,
        categoryName: String,
        diffName: String,
        openPi: PendingIntent
    ): android.app.Notification {
        val category   = runCatching { TaskCategory.valueOf(categoryName) }.getOrDefault(TaskCategory.OTHER)
        val difficulty = runCatching { TaskDifficulty.valueOf(diffName) }.getOrDefault(TaskDifficulty.NORMAL)
        val xpEarned   = (category.xpReward * difficulty.multiplier).roundToInt()
        val hpLine     = if (category.hpRestore > 0) " | +${category.hpRestore} HP" else ""

        val bigText =
            "\"$taskTitle\"\n" +
            "Categorie: ${category.displayName} | ${difficulty.displayName}\n" +
            "Recompensa: +${xpEarned} XP | +${category.statBonusValue} ${category.statBonus.name}$hpLine\n" +
            "Expira in 1 ora!"

        val completeIntent = Intent(context, QuickCompleteReceiver::class.java).apply {
            putExtra(QuickCompleteReceiver.EXTRA_TASK_ID, taskId)
            putExtra(QuickCompleteReceiver.EXTRA_NOTIF_ID, notifId)
        }
        val completePi = PendingIntent.getBroadcast(
            context,
            (taskId % Int.MAX_VALUE).toInt() + 100_000,
            completeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, NotificationHelper.CHANNEL_DEADLINE)
            .setSmallIcon(R.drawable.ic_stat_notify)
            .setContentTitle("DEADLINE APROAPE!")
            .setContentText("Quest: \"$taskTitle\" expira in 1 ora")
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setContentIntent(openPi)
            .addAction(0, "COMPLETE QUEST", completePi)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
    }

    private fun buildDailyNotif(context: Context, openPi: PendingIntent): android.app.Notification {
        val stats      = UserStatsPreferences(context).loadUserStats()
        val streak     = stats.currentStreak
        val best       = stats.bestStreak
        val weekGoal   = 7
        val weekProg   = (streak % weekGoal).coerceIn(0, weekGoal)

        val bigText =
            "Streak activ: $streak ${if (streak == 1) "zi" else "zile"}\n" +
            "Best streak: $best zile\n\n" +
            "Completeaza cel putin un quest azi\npentru a-ti mentine streak-ul!"

        return NotificationCompat.Builder(context, NotificationHelper.CHANNEL_DAILY)
            .setSmallIcon(R.drawable.ic_stat_notify)
            .setContentTitle("LEVELUP LIFE – Quest Daily")
            .setContentText("Streak: $streak ${if (streak == 1) "zi" else "zile"} | Nu rupe lantul!")
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setProgress(weekGoal, weekProg, false)
            .setContentIntent(openPi)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
    }

    companion object {
        const val EXTRA_IS_DAILY        = "is_daily"
        const val EXTRA_TASK_ID         = "task_id"
        const val EXTRA_TASK_TITLE      = "task_title"
        const val EXTRA_TASK_CATEGORY   = "task_category"
        const val EXTRA_TASK_DIFFICULTY = "task_difficulty"
        private const val NOTIF_ID_DAILY = 999_888
    }
}
