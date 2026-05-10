package com.example.leveluplife.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.leveluplife.data.model.TaskCategory
import com.example.leveluplife.data.model.TaskDifficulty
import java.util.Calendar

object NotificationHelper {

    const val CHANNEL_DEADLINE = "levelup_deadline"
    const val CHANNEL_DAILY    = "levelup_daily"

    private const val EXTRA_TASK_ID    = "task_id"
    private const val EXTRA_TASK_TITLE = "task_title"
    private const val EXTRA_IS_DAILY   = "is_daily"

    private const val DAILY_ALARM_REQUEST = 9_999_999

    fun createChannels(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        NotificationChannel(
            CHANNEL_DEADLINE,
            "Deadline Quests",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Alerte pentru quest-uri cu deadline aproape"
            nm.createNotificationChannel(this)
        }

        NotificationChannel(
            CHANNEL_DAILY,
            "Reminder Zilnic",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Reminder zilnic pentru quest-uri"
            nm.createNotificationChannel(this)
        }
    }

    fun scheduleDeadlineReminder(
        context: Context,
        taskId: Long,
        taskTitle: String,
        deadlineMs: Long,
        category: TaskCategory = TaskCategory.OTHER,
        difficulty: TaskDifficulty = TaskDifficulty.NORMAL
    ) {
        val triggerAt = deadlineMs - 3_600_000L // 1h before deadline
        if (triggerAt <= System.currentTimeMillis()) return

        val intent = Intent(context, TaskReminderReceiver::class.java).apply {
            putExtra(EXTRA_TASK_ID, taskId)
            putExtra(EXTRA_TASK_TITLE, taskTitle)
            putExtra(EXTRA_IS_DAILY, false)
            putExtra(TaskReminderReceiver.EXTRA_TASK_CATEGORY, category.name)
            putExtra(TaskReminderReceiver.EXTRA_TASK_DIFFICULTY, difficulty.name)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            taskId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
    }

    fun cancelDeadlineReminder(context: Context, taskId: Long) {
        val intent = Intent(context, TaskReminderReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            taskId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pi)
    }

    fun scheduleDailyReminder(context: Context, hourOfDay: Int, minute: Int) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hourOfDay)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_MONTH, 1)
        }
        val intent = Intent(context, TaskReminderReceiver::class.java).apply {
            putExtra(EXTRA_IS_DAILY, true)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            DAILY_ALARM_REQUEST,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.setRepeating(AlarmManager.RTC_WAKEUP, cal.timeInMillis, AlarmManager.INTERVAL_DAY, pi)
    }

    fun cancelDailyReminder(context: Context) {
        val intent = Intent(context, TaskReminderReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            DAILY_ALARM_REQUEST,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pi)
    }
}
