package com.rakshith.mypersonalos.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.rakshith.mypersonalos.MainActivity
import com.rakshith.mypersonalos.R

/**
 * A deliberately data-free home-screen tile. It never reads the finance
 * database and never renders amounts, balances or budgets; its only job is to
 * open the Add expense sheet so a daily expense is one tap away.
 */
class MonthlyMoneyWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val addExpense = addExpensePending(context)
        ids.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_monthly_money)
            views.setOnClickPendingIntent(R.id.widget_money_root, addExpense)
            views.setOnClickPendingIntent(R.id.widget_money_add_expense, addExpense)
            manager.updateAppWidget(widgetId, views)
        }
    }

    companion object {
        private const val REQUEST_ADD_EXPENSE = 4602

        private fun addExpensePending(context: Context): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                putExtra(MainActivity.EXTRA_NAVIGATION_ROUTE, "money?add=expense")
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                )
            }
            return PendingIntent.getActivity(
                context,
                REQUEST_ADD_EXPENSE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}
