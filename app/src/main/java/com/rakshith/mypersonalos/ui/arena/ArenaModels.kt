package com.rakshith.mypersonalos.ui.arena

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

/** One team line in a cricket scorecard parsed from the public livescores feed. */
data class CricketSide(
    val name: String,
    val score: String?,
    val batting: Boolean
)

data class CricketMatch(
    val id: String,
    val rawTitle: String,
    val sideA: CricketSide?,
    val sideB: CricketSide?,
    val link: String,
    val isIndia: Boolean
)

data class F1Race(
    val season: String,
    val round: Int,
    val raceName: String,
    val circuitName: String,
    val locality: String,
    val country: String,
    val date: String,
    val timeUtc: String?,
    val url: String?
) {
    val place: String
        get() = listOf(locality, country)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")

    /** Start instant in UTC; dates without a time use midnight UTC. */
    val startsAt: Instant?
        get() = runCatching {
            val day = LocalDate.parse(date)
            val time = timeUtc
                ?.trim()
                ?.removeSuffix("Z")
                ?.takeIf { it.isNotBlank() }
                ?.let { LocalTime.parse(it) }
                ?: LocalTime.MIDNIGHT
            day.atTime(time).toInstant(ZoneOffset.UTC)
        }.getOrNull()
}

data class F1PodiumEntry(
    val position: Int,
    val driverName: String,
    val code: String,
    val constructorName: String,
    val points: String,
    val timeOrStatus: String
)

data class F1LastRace(
    val raceName: String,
    val circuitName: String,
    val place: String,
    val date: String,
    val podium: List<F1PodiumEntry>,
    val season: String? = null,
    val round: Int? = null
)

data class F1DriverStanding(
    val position: Int,
    val driverName: String,
    val code: String,
    val constructorName: String,
    val nationality: String,
    val points: String,
    val wins: Int
)

data class F1ConstructorStanding(
    val position: Int,
    val name: String,
    val nationality: String,
    val points: String,
    val wins: Int
)

data class F1NewsItem(
    val id: String,
    val title: String,
    val link: String,
    val summary: String,
    val publishedAtMillis: Long
)

data class F1Snapshot(
    val season: String?,
    val round: Int?,
    val nextRace: F1Race?,
    val lastRace: F1LastRace?,
    val drivers: List<F1DriverStanding>,
    val constructors: List<F1ConstructorStanding>,
    val news: List<F1NewsItem>
) {
    val isEmpty: Boolean
        get() = nextRace == null && lastRace == null && drivers.isEmpty() &&
            constructors.isEmpty() && news.isEmpty()

    val hasSeasonInfo: Boolean
        get() = season != null || round != null || lastRace != null || nextRace != null
}
