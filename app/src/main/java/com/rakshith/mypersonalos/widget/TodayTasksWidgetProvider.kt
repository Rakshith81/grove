package com.rakshith.mypersonalos.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.View
import android.widget.RemoteViews
import com.rakshith.mypersonalos.MainActivity
import com.rakshith.mypersonalos.R
import com.rakshith.mypersonalos.ui.tasks.data.TaskDatabase
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class TodayTasksWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        updateAll(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action in REFRESH_ACTIONS) updateAll(context)
    }

    companion object {
        const val ACTION_TOGGLE_TASK = "com.rakshith.mypersonalos.widget.TOGGLE_TASK"
        const val EXTRA_TASK_ID = "task_id"

        private const val ROW_COUNT = 3
        private const val REQUEST_OPEN_TASKS = 4501
        private const val REQUEST_ADD_TASK = 4502

        private val REFRESH_ACTIONS = setOf(
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_LOCALE_CHANGED
        )

        private val rowIds = intArrayOf(
            R.id.widget_task_row_1,
            R.id.widget_task_row_2,
            R.id.widget_task_row_3
        )
        private val titleIds = intArrayOf(
            R.id.widget_task_1,
            R.id.widget_task_2,
            R.id.widget_task_3
        )
        private val checkIds = intArrayOf(
            R.id.widget_check_1,
            R.id.widget_check_2,
            R.id.widget_check_3
        )

        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        private val mutex = Mutex()

        fun updateAll(context: Context) {
            val app = context.applicationContext
            scope.launch { runCatching { renderAll(app) } }
        }

        suspend fun renderAll(context: Context) {
            mutex.withLock {
                val manager = AppWidgetManager.getInstance(context)
                val ids = manager.getAppWidgetIds(
                    ComponentName(context, TodayTasksWidgetProvider::class.java)
                )
                if (ids.isEmpty()) return

                val todayDate = LocalDate.now()
                val today = todayDate.toString()
                val dao = TaskDatabase.get(context).taskDao()
                val todayTasks = runCatching { dao.getTodayTasksForWidget(today) }.getOrDefault(emptyList())
                val overdue = runCatching { dao.getOverdueTasksForWidget(today) }.getOrDefault(emptyList())
                val doneToday = todayTasks.count { it.isCompleted }
                val summary = WidgetFormatting.tasksSummary(todayTasks.size, doneToday, overdue.size)
                val heading = WidgetFormatting.dayHeading(todayDate)

                // Today's open tasks lead, then anything overdue, then finished items.
                val display = buildList {
                    addAll(todayTasks.filterNot { it.isCompleted })
                    addAll(overdue)
                    addAll(todayTasks.filter { it.isCompleted })
                }.take(ROW_COUNT)

                val openTasks = openAppPending(context, "tasks?tab=0", REQUEST_OPEN_TASKS)
                val addTask = openAppPending(context, "tasks?tab=0&add=1", REQUEST_ADD_TASK)
                val ink = context.getColor(R.color.widget_ink)
                val inkMuted = context.getColor(R.color.widget_ink_muted)
                val expense = context.getColor(R.color.widget_expense)

                ids.forEach { widgetId ->
                    val views = RemoteViews(context.packageName, R.layout.widget_today_tasks)
                    views.setTextViewText(R.id.widget_tasks_date, heading)
                    views.setTextViewText(R.id.widget_task_summary, summary)
                    views.setOnClickPendingIntent(R.id.widget_tasks_root, openTasks)
                    views.setOnClickPendingIntent(R.id.widget_tasks_add, addTask)
                    views.setOnClickPendingIntent(R.id.widget_open_tasks, openTasks)

                    if (display.isEmpty()) {
                        views.setViewVisibility(R.id.widget_tasks_list, View.GONE)
                        views.setViewVisibility(R.id.widget_tasks_empty, View.VISIBLE)
                    } else {
                        views.setViewVisibility(R.id.widget_tasks_list, View.VISIBLE)
                        views.setViewVisibility(R.id.widget_tasks_empty, View.GONE)
                    }

                    rowIds.forEachIndexed { index, rowId ->
                        val task = display.getOrNull(index)
                        if (task == null) {
                            views.setViewVisibility(rowId, View.GONE)
                            return@forEachIndexed
                        }
                        views.setViewVisibility(rowId, View.VISIBLE)
                        val isOverdue = task.scheduledDate < today
                        val prefix = when {
                            task.isCompleted -> "✓ "
                            isOverdue -> "Overdue · "
                            else -> "○ "
                        }
                        views.setTextViewText(titleIds[index], prefix + task.title)
                        views.setTextColor(
                            titleIds[index],
                            when {
                                task.isCompleted -> inkMuted
                                isOverdue -> expense
                                else -> ink
                            }
                        )
                        views.setTextViewText(checkIds[index], if (task.isCompleted) "↺" else "✓")
                        views.setContentDescription(
                            checkIds[index],
                            if (task.isCompleted) "Mark ${task.title} as not done"
                            else "Mark ${task.title} as done"
                        )
                        views.setOnClickPendingIntent(titleIds[index], openTasks)
                        val toggle = Intent(context, TaskWidgetActionReceiver::class.java).apply {
                            action = ACTION_TOGGLE_TASK
                            putExtra(EXTRA_TASK_ID, task.id)
                            data = Uri.parse("mypersonalos-widget://task/${Uri.encode(task.id)}")
                        }
                        views.setOnClickPendingIntent(
                            checkIds[index],
                            PendingIntent.getBroadcast(
                                context,
                                task.id.hashCode(),
                                toggle,
                                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                            )
                        )
                    }
                    manager.updateAppWidget(widgetId, views)
                }
            }
        }

        private fun openAppPending(context: Context, route: String, requestCode: Int): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                putExtra(MainActivity.EXTRA_NAVIGATION_ROUTE, route)
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                )
            }
            return PendingIntent.getActivity(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}
