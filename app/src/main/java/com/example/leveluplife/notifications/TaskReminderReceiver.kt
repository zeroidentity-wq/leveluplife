package com.example.leveluplife.notifications

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.leveluplife.MainActivity
import com.example.leveluplife.R

class TaskReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val isDaily   = intent.getBooleanExtra("is_daily", false)
        val taskId    = intent.getLongExtra("task_id", 0L)
        val taskTitle = intent.getStringExtra("task_title") ?: "Quest"

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingOpen = PendingIntent.getActivity(
            context, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val (channelId, title, text, notifId) = if (isDaily) {
            Quad(
                NotificationHelper.CHANNEL_DAILY,
                "LEVELUP LIFE - Reminder Zilnic",
                "Quest-urile te asteapta! Nu rupe streak-ul.",
                999_888
            )
        } else {
            Quad(
                NotificationHelper.CHANNEL_DEADLINE,
                "!! DEADLINE APROAPE !!",
                "Quest: \"$taskTitle\" expira in 1 ora.",
                taskId.toInt()
            )
        }

        val notif = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(pendingOpen)
            .setAutoCancel(true)
            .setPriority(
                if (isDaily) NotificationCompat.PRIORITY_DEFAULT
                else NotificationCompat.PRIORITY_HIGH
            )
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(notifId, notif)
    }

    private data class Quad(
        val channelId: String,
        val title: String,
        val text: String,
        val notifId: Int
    )
}
