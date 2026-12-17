package com.rakshith.mypersonalos.widget

import android.content.Context
import com.rakshith.mypersonalos.ui.readlisten.data.ReadingDatabase
import com.rakshith.mypersonalos.ui.tasks.data.TaskDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch

/**
 * Keeps the data-backed Grove widgets in sync while the process is alive.
 * Room flows emit after any local write (including restores and widget
 * toggles), so the home screen never waits for the next periodic refresh.
 * The Money widget is intentionally not observed here: it holds no finance
 * data at all.
 */
@OptIn(FlowPreview::class)
object GroveWidgets {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var started = false

    fun start(context: Context) {
        if (started) return
        synchronized(this) {
            if (started) return
            started = true
            val app = context.applicationContext
            val taskDao = TaskDatabase.get(app).taskDao()
            val readingDao = ReadingDatabase.get(app).readingDao()

            scope.launch {
                taskDao.observeTasks().debounce(250).collect {
                    TodayTasksWidgetProvider.updateAll(app)
                }
            }
            scope.launch {
                readingDao.observeItems().debounce(250).collect {
                    ReadingWidgetProvider.updateAll(app)
                }
            }
        }
    }

    fun refreshAll(context: Context) {
        val app = context.applicationContext
        TodayTasksWidgetProvider.updateAll(app)
        ReadingWidgetProvider.updateAll(app)
    }
}
