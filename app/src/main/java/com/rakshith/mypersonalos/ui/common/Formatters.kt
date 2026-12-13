package com.rakshith.mypersonalos.ui.common

import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Currency
import java.util.Locale

private val indianLocale = Locale.forLanguageTag("en-IN")

/** Money is stored as integer paise. Display never uses floating point maths. */
fun formatMoney(paise: Long, showPaise: Boolean = false): String {
    val formatter = NumberFormat.getCurrencyInstance(indianLocale).apply {
        currency = Currency.getInstance("INR")
        maximumFractionDigits = if (showPaise) 2 else 0
        minimumFractionDigits = if (showPaise) 2 else 0
    }
    return formatter.format(paise / 100.0)
}

fun formatSignedMoney(paise: Long, isIncome: Boolean, showPaise: Boolean = false): String =
    (if (isIncome) "+" else "−") + formatMoney(kotlin.math.abs(paise), showPaise)

fun formatCompactMoney(paise: Long): String {
    val rupees = paise / 100.0
    val absolute = kotlin.math.abs(rupees)
    return when {
        absolute >= 10_000_000 -> "₹%.2fCr".format(Locale.US, rupees / 10_000_000)
        absolute >= 100_000 -> "₹%.2fL".format(Locale.US, rupees / 100_000)
        absolute >= 1_000 -> "₹%.1fk".format(Locale.US, rupees / 1_000)
        else -> formatMoney(paise)
    }
}

fun monthTitle(month: YearMonth, short: Boolean = false): String {
    val pattern = if (short) "MMM yyyy" else "MMMM yyyy"
    return month.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
}

fun monthKey(month: YearMonth): String = month.toString()

fun epochToLocalDate(epochMillis: Long): LocalDate =
    Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDate()

fun startOfMonthMillis(month: YearMonth): Long =
    month.atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun endOfMonthMillis(month: YearMonth): Long =
    month.plusMonths(1).atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun localDateToEpochMillis(date: LocalDate): Long =
    date.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun epochToUtcDateMillis(epochMillis: Long): Long =
    epochToLocalDate(epochMillis).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun utcDateMillisToLocalDate(utcMillis: Long): LocalDate =
    LocalDate.ofEpochDay(utcMillis / 86_400_000L)

fun humanDate(epochMillis: Long): String {
    val date = epochToLocalDate(epochMillis)
    val today = LocalDate.now()
    return when (date) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        else -> date.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault()))
    }
}

fun longDate(epochMillis: Long): String {
    val date = epochToLocalDate(epochMillis)
    val today = LocalDate.now()
    return when (date) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        else -> date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))
    }
}

fun formatTime(minuteOfDay: Int?): String =
    minuteOfDay?.let { String.format(Locale.getDefault(), "%02d:%02d", it / 60, it % 60) } ?: ""

fun greetingForHour(hour: Int): String = when (hour) {
    in 5..11 -> "Good morning"
    in 12..16 -> "Good afternoon"
    in 17..21 -> "Good evening"
    else -> "Good night"
}

fun todayLong(): String =
    LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))

fun percentage(part: Long, whole: Long): Int =
    if (whole <= 0L) 0 else ((part.toDouble() / whole.toDouble()) * 100).toInt().coerceIn(0, 999)

fun safePercent(part: Long, whole: Long): Float =
    if (whole <= 0L) 0f else (part.toDouble() / whole.toDouble()).toFloat().coerceIn(0f, 1f)
