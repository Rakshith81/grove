package com.rakshith.mypersonalos.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.rakshith.mypersonalos.MainActivity
import com.rakshith.mypersonalos.R
import com.rakshith.mypersonalos.ui.money.data.FinanceDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Currency
import java.util.Locale

class MonthlyMoneyWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = updateAll(context, manager, ids)

    companion object {
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            updateAll(context, manager, manager.getAppWidgetIds(ComponentName(context, MonthlyMoneyWidgetProvider::class.java)))
        }

        private fun updateAll(context: Context, manager: AppWidgetManager, ids: IntArray) {
            if (ids.isEmpty()) return
            CoroutineScope(Dispatchers.IO).launch {
                val month = YearMonth.now()
                val zone = ZoneId.systemDefault()
                val start = month.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
                val end = month.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
                val entries = runCatching { FinanceDatabase.getInstance(context).financeDao().getTransactionsForWidget() }.getOrDefault(emptyList())
                    .filter { it.occurredAtMillis >= start && it.occurredAtMillis < end }
                val income = entries.filter { it.isIncome }.sumOf { it.amountPaise }
                val expenses = entries.filterNot { it.isIncome }.sumOf { it.amountPaise }
                val format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN")).apply {
                    currency = Currency.getInstance("INR")
                    maximumFractionDigits = 0
                    minimumFractionDigits = 0
                }
                val monthTitle = month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))
                ids.forEach { id ->
                    val views = RemoteViews(context.packageName, R.layout.widget_monthly_money)
                    views.setTextViewText(R.id.widget_money_month, monthTitle)
                    views.setTextViewText(R.id.widget_money_income, "Income  ${format.format(income / 100.0)}")
                    views.setTextViewText(R.id.widget_money_expenses, "Expenses  ${format.format(expenses / 100.0)}")
                    views.setTextViewText(R.id.widget_money_net, "Net  ${format.format((income - expenses) / 100.0)}")
                    val open = Intent(context, MainActivity::class.java)
                        .putExtra(MainActivity.EXTRA_NAVIGATION_ROUTE, "money")
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    views.setOnClickPendingIntent(R.id.widget_money_root, PendingIntent.getActivity(context, id + 1000, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
                    manager.updateAppWidget(id, views)
                }
            }
        }
    }
}
