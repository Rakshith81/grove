package com.rakshith.mypersonalos.ui.arena

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val raceDateFormatter = DateTimeFormatter.ofPattern("EEE d MMM yyyy", Locale.US)
private val raceDateTimeFormatter = DateTimeFormatter.ofPattern("EEE d MMM · HH:mm", Locale.US)
private val shortDateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.US)
private val newsDateFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.US)
private val savedFormatter = DateTimeFormatter.ofPattern("d MMM · HH:mm", Locale.US)

/**
 * Local schedule line for an F1 race. Timed races show local date + time;
 * date-only races show ONLY the calendar date and never invent a clock time.
 */
fun formatRaceDate(
    race: F1Race,
    zone: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.US
): String {
    val instant = race.startsAtOrNull
    if (instant != null && race.hasTime) {
        val formatter = if (locale == Locale.US) raceDateTimeFormatter
        else DateTimeFormatter.ofPattern("EEE d MMM · HH:mm", locale)
        return "${formatter.format(instant.atZone(zone))} local"
    }
    val date = runCatching { LocalDate.parse(race.date) }.getOrNull() ?: return race.date
    val formatter = if (locale == Locale.US) raceDateFormatter
    else DateTimeFormatter.ofPattern("EEE d MMM yyyy", locale)
    return formatter.format(date)
}

fun formatShortDate(date: String): String =
    runCatching { shortDateFormatter.format(LocalDate.parse(date)) }.getOrDefault(date)

fun formatNewsDate(millis: Long): String =
    runCatching {
        newsDateFormatter.format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))
    }.getOrDefault("")

fun formatSavedAt(millis: Long): String =
    runCatching {
        savedFormatter.format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))
    }.getOrDefault("")
