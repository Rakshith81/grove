package com.rakshith.mypersonalos.ui.tasks

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.rakshith.mypersonalos.ui.tasks.data.TaskDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TaskAlarmRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_TIME_CHANGED && intent.action != Intent.ACTION_TIMEZONE_CHANGED) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                TaskDatabase.get(context).taskDao().getActiveReminderTasks().forEach { TaskReminderScheduler.schedule(context, it) }
            }
            pending.finish()
        }
    }
}
