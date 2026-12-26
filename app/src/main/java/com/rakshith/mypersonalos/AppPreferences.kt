package com.rakshith.mypersonalos

import android.content.Context
import com.rakshith.mypersonalos.ui.readlisten.data.ReadingDefaults

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun from(value: String?): ThemeMode = entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}

/**
 * Small, private preferences. Durable app records live in Room; only appearance
 * and the greeting name are kept here.
 */
class AppPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    var themeMode: ThemeMode
        get() = ThemeMode.from(prefs.getString(KEY_THEME, null))
        set(value) = prefs.edit().putString(KEY_THEME, value.name).apply()

    var displayName: String
        get() = prefs.getString(KEY_NAME, "Rakshith").orEmpty().ifBlank { "Rakshith" }
        set(value) = prefs.edit().putString(KEY_NAME, value.trim().take(30)).apply()

    var balanceHidden: Boolean
        get() = prefs.getBoolean(KEY_HIDE_BALANCE, false)
        set(value) = prefs.edit().putBoolean(KEY_HIDE_BALANCE, value).apply()

    var foodBudgetPaise: Long
        get() = prefs.getLong(KEY_FOOD_BUDGET, 500_000L)
        set(value) = prefs.edit().putLong(KEY_FOOD_BUDGET, value.coerceAtLeast(0L)).apply()

    var proteinTargetGrams: Int
        get() = prefs.getInt(KEY_PROTEIN_TARGET, 65)
        set(value) = prefs.edit().putInt(KEY_PROTEIN_TARGET, value.coerceIn(30, 150)).apply()

    /** Topic keys followed by the local Read & Listen recommender. */
    var readingTopics: Set<String>
        get() = prefs.getStringSet(KEY_READING_TOPICS, ReadingDefaults.defaultTopics)?.toSet()
            ?: ReadingDefaults.defaultTopics
        set(value) = prefs.edit().putStringSet(KEY_READING_TOPICS, value).apply()

    /** Prevents the curated starter pack reappearing after the user removes it. */
    var readingSeeded: Boolean
        get() = prefs.getBoolean(KEY_READING_SEEDED, false)
        set(value) = prefs.edit().putBoolean(KEY_READING_SEEDED, value).apply()

    /** Mute toggle for the looping F1 engine sound in the Arena Formula 1 tab. */
    var arenaF1SoundEnabled: Boolean
        get() = prefs.getBoolean(KEY_ARENA_F1_SOUND, true)
        set(value) = prefs.edit().putBoolean(KEY_ARENA_F1_SOUND, value).apply()

    private companion object {
        const val FILE = "mypersonalos_preferences"
        const val KEY_THEME = "theme_mode"
        const val KEY_NAME = "display_name"
        const val KEY_HIDE_BALANCE = "hide_balance"
        const val KEY_FOOD_BUDGET = "food_budget_paise"
        const val KEY_PROTEIN_TARGET = "protein_target_grams"
        const val KEY_READING_TOPICS = "reading_topics"
        const val KEY_READING_SEEDED = "reading_seeded"
        const val KEY_ARENA_F1_SOUND = "arena_f1_sound_enabled"
    }
}
