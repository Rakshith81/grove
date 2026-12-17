package com.rakshith.mypersonalos.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.rakshith.mypersonalos.AppPreferences
import com.rakshith.mypersonalos.MainActivity
import com.rakshith.mypersonalos.R
import com.rakshith.mypersonalos.ui.readlisten.ReadingRecommendations
import com.rakshith.mypersonalos.ui.readlisten.data.ReadingDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Home-screen edition of Read & Listen: today's top story and podcast. */
class ReadingWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        updateAll(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action in REFRESH_ACTIONS) updateAll(context)
    }

    companion object {
        private const val REQUEST_OPEN_READING = 4701

        private val REFRESH_ACTIONS = setOf(
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_LOCALE_CHANGED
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
                    ComponentName(context, ReadingWidgetProvider::class.java)
                )
                if (ids.isEmpty()) return

                val items = runCatching {
                    ReadingDatabase.get(context).readingDao().getRecentItems(300)
                }.getOrDefault(emptyList())
                val topics = AppPreferences(context).readingTopics
                val brief = ReadingRecommendations.dailyBrief(items, topics)
                val story = brief.stories.firstOrNull()
                val podcast = brief.podcast

                val openReading = openAppPending(context)

                ids.forEach { widgetId ->
                    val views = RemoteViews(context.packageName, R.layout.widget_reading)
                    views.setViewVisibility(R.id.widget_reading_podcast_label, View.GONE)
                    views.setViewVisibility(R.id.widget_reading_podcast, View.GONE)
                    when {
                        items.isEmpty() -> {
                            views.setTextViewText(R.id.widget_reading_story_label, "GETTING READY")
                            views.setTextViewText(
                                R.id.widget_reading_story,
                                "Open Read & Listen to fetch today’s English news and podcasts."
                            )
                        }
                        story == null && podcast == null -> {
                            views.setTextViewText(R.id.widget_reading_story_label, "ALL CAUGHT UP")
                            views.setTextViewText(
                                R.id.widget_reading_story,
                                "You’ve read today’s edition. Fresh stories will arrive on the next refresh."
                            )
                        }
                        story != null -> {
                            views.setTextViewText(
                                R.id.widget_reading_story_label,
                                "TOP STORY · ${story.sourceTitle}"
                            )
                            views.setTextViewText(R.id.widget_reading_story, story.title)
                            if (podcast != null) {
                                views.setViewVisibility(R.id.widget_reading_podcast_label, View.VISIBLE)
                                views.setViewVisibility(R.id.widget_reading_podcast, View.VISIBLE)
                                views.setTextViewText(
                                    R.id.widget_reading_podcast_label,
                                    "PODCAST · ${podcast.sourceTitle}"
                                )
                                views.setTextViewText(R.id.widget_reading_podcast, podcast.title)
                            }
                        }
                        podcast != null -> {
                            views.setTextViewText(
                                R.id.widget_reading_story_label,
                                "PODCAST · ${podcast.sourceTitle}"
                            )
                            views.setTextViewText(R.id.widget_reading_story, podcast.title)
                        }
                    }
                    views.setOnClickPendingIntent(R.id.widget_reading_root, openReading)
                    manager.updateAppWidget(widgetId, views)
                }
            }
        }

        private fun openAppPending(context: Context): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                putExtra(MainActivity.EXTRA_NAVIGATION_ROUTE, "readlisten")
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                )
            }
            return PendingIntent.getActivity(
                context,
                REQUEST_OPEN_READING,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}
