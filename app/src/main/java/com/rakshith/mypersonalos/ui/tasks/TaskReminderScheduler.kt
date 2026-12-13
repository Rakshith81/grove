package com.rakshith.mypersonalos.ui.tasks

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.rakshith.mypersonalos.MainActivity
import com.rakshith.mypersonalos.ui.tasks.data.TaskEntity
import java.time.LocalDate
import java.time.ZoneId

object TaskReminderScheduler {
    private const val CHANNEL_ID = "task_reminders"
    private const val EXTRA_TITLE = "task_title"
    private const val EXTRA_DESCRIPTION = "task_description"

    fun schedule(context: Context, task: TaskEntity) {
        if (!task.reminderEnabled || task.isCompleted || task.scheduledMinute == null) return
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val triggerAt = runCatching {
            LocalDate.parse(task.scheduledDate)
                .atTime(task.scheduledMinute / 60, task.scheduledMinute % 60)
                .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }.getOrNull() ?: return
        if (triggerAt <= System.currentTimeMillis()) return
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val pending = pendingIntent(context, task.id, task.title, task.description)
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
    }

    fun cancel(context: Context, taskId: String) {
        val intent = reminderIntent(context, taskId)
        val pending = PendingIntent.getBroadcast(context, taskId.hashCode(), intent, PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
        if (pending != null) {
            context.getSystemService(AlarmManager::class.java)?.cancel(pending)
            pending.cancel()
        }
    }

    private fun pendingIntent(context: Context, taskId: String, title: String, description: String): PendingIntent =
        PendingIntent.getBroadcast(context, taskId.hashCode(), reminderIntent(context, taskId).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_DESCRIPTION, description)
        }, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    private fun reminderIntent(context: Context, taskId: String) = Intent(context, TaskReminderReceiver::class.java).apply {
        action = "com.rakshith.mypersonalos.TASK_REMINDER"
        data = Uri.parse("mypersonalos://task-reminder/$taskId")
    }

    internal fun showNotification(context: Context, intent: Intent) {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val manager = context.getSystemService(android.app.NotificationManager::class.java) ?: return
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(android.app.NotificationChannel(CHANNEL_ID, "Task reminders", android.app.NotificationManager.IMPORTANCE_HIGH))
        }
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Scheduled task"
        val description = intent.getStringExtra(EXTRA_DESCRIPTION).orEmpty().ifBlank { "It’s time for this item on your schedule." }
        val taskIntent = Intent(context, MainActivity::class.java)
            .putExtra(MainActivity.EXTRA_NAVIGATION_ROUTE, "tasks?tab=2")
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val contentPendingIntent = PendingIntent.getActivity(context, (intent.data?.lastPathSegment ?: title).hashCode(), taskIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(description)
            .setStyle(NotificationCompat.BigTextStyle().bigText(description))
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        NotificationManagerCompat.from(context).notify((intent.data?.lastPathSegment ?: title).hashCode(), notification)
    }
}

class TaskReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        TaskReminderScheduler.showNotification(context, intent)
    }
}
