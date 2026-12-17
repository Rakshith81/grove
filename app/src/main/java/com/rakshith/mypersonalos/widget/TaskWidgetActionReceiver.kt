package com.rakshith.mypersonalos.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.rakshith.mypersonalos.ui.tasks.TaskReminderScheduler
import com.rakshith.mypersonalos.ui.tasks.data.TaskDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TaskWidgetActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TodayTasksWidgetProvider.ACTION_TOGGLE_TASK) return
        val taskId = intent.getStringExtra(TodayTasksWidgetProvider.EXTRA_TASK_ID) ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                runCatching {
                    val dao = TaskDatabase.get(context).taskDao()
                    dao.getTask(taskId)?.let { task ->
                        val completed = !task.isCompleted
                        dao.setCompleted(taskId, completed, if (completed) System.currentTimeMillis() else null)
                        if (completed) TaskReminderScheduler.cancel(context, taskId)
                        else TaskReminderScheduler.schedule(
                            context,
                            task.copy(isCompleted = false, completedAtMillis = null)
                        )
                    }
                }
                runCatching { TodayTasksWidgetProvider.renderAll(context.applicationContext) }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
