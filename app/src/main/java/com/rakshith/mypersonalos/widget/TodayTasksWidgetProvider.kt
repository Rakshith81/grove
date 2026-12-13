package com.rakshith.mypersonalos.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.rakshith.mypersonalos.MainActivity
import com.rakshith.mypersonalos.R
import com.rakshith.mypersonalos.ui.tasks.data.TaskDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

class TodayTasksWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        updateAll(context, manager, ids)
    }

    companion object {
        const val ACTION_TOGGLE_TASK = "com.rakshith.mypersonalos.widget.TOGGLE_TASK"
        const val EXTRA_TASK_ID = "task_id"

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(android.content.ComponentName(context, TodayTasksWidgetProvider::class.java))
            updateAll(context, manager, ids)
        }

        private fun updateAll(context: Context, manager: AppWidgetManager, ids: IntArray) {
            if (ids.isEmpty()) return
            CoroutineScope(Dispatchers.IO).launch {
                val tasks = runCatching { TaskDatabase.get(context).taskDao().getTasksForWidget(LocalDate.now().toString()) }.getOrDefault(emptyList())
                val total = tasks.size
                ids.forEach { id ->
                    val views = RemoteViews(context.packageName, R.layout.widget_today_tasks)
                    views.setTextViewText(R.id.widget_task_summary, if (total == 0) "Nothing scheduled today" else "$total tasks shown · tap ✓ to complete")
                    val titleIds = listOf(R.id.widget_task_1, R.id.widget_task_2, R.id.widget_task_3)
                    val checkIds = listOf(R.id.widget_check_1, R.id.widget_check_2, R.id.widget_check_3)
                    titleIds.forEachIndexed { index, titleId ->
                        val task = tasks.getOrNull(index)
                        views.setTextViewText(titleId, task?.let { (if (it.isCompleted) "✓ " else "○ ") + it.title } ?: "")
                        views.setViewVisibility(titleId, if (task == null) android.view.View.GONE else android.view.View.VISIBLE)
                        views.setViewVisibility(checkIds[index], if (task == null) android.view.View.GONE else android.view.View.VISIBLE)
                        task?.let {
                            val toggle = Intent(context, TaskWidgetActionReceiver::class.java).apply {
                                action = ACTION_TOGGLE_TASK
                                putExtra(EXTRA_TASK_ID, it.id)
                                data = android.net.Uri.parse("mypersonalos-widget://task/${it.id}")
                            }
                            views.setOnClickPendingIntent(checkIds[index], PendingIntent.getBroadcast(context, it.id.hashCode(), toggle, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
                        }
                    }
                    val open = Intent(context, MainActivity::class.java)
                        .putExtra(MainActivity.EXTRA_NAVIGATION_ROUTE, "tasks?tab=0")
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    views.setOnClickPendingIntent(R.id.widget_open_tasks, PendingIntent.getActivity(context, id, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
                    manager.updateAppWidget(id, views)
                }
            }
        }
    }
}
