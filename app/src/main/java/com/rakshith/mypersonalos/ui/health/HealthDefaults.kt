package com.rakshith.mypersonalos.ui.health

import com.rakshith.mypersonalos.ui.health.data.DietMealEntity
import com.rakshith.mypersonalos.ui.health.data.WorkoutExerciseEntity
import java.util.UUID

private data class SeedExercise(
    val day: Int,
    val name: String,
    val sets: String,
    val reps: String,
    val tempo: String = "3:1:2:1"
)

private val seedExercises = listOf(
    // Day 1 — Push
    SeedExercise(1, "Incline DB Press", "3–4", "8–10"),
    SeedExercise(1, "Chest Press Machine / Cable Fly", "2", "10–12"),
    SeedExercise(1, "Machine Shoulder Press", "3", "8–10"),
    SeedExercise(1, "DB Lateral Raises", "3", "12–15"),
    SeedExercise(1, "Cable Triceps Pushdown", "3", "12–15"),

    // Day 2 — Pull
    SeedExercise(2, "Lat Pulldown", "3", "8–10"),
    SeedExercise(2, "Chest-Supported Row", "2", "8–10"),
    SeedExercise(2, "Seated Row", "2", "10–12"),
    SeedExercise(2, "Rear Delt Fly", "3", "12–15"),
    SeedExercise(2, "Incline DB Curls", "3", "10–12"),
    SeedExercise(2, "Hanging Leg Raises", "3", "10–15", "Abs"),

    // Day 3 — Legs
    SeedExercise(3, "Hamstring Curl", "3", "8–10"),
    SeedExercise(3, "Front Squat / Hack Squat", "2", "6–8"),
    SeedExercise(3, "Leg Press", "2", "10–12"),
    SeedExercise(3, "Leg Extension", "2", "12–15"),
    SeedExercise(3, "Standing / Seated Calf Raise", "3", "12–15"),

    // Day 4 — Upper body
    SeedExercise(4, "Flat DB Press / Incline Press", "3", "6–8"),
    SeedExercise(4, "Cable Chest Fly", "2", "12–15"),
    SeedExercise(4, "Lat Pulldown [Neutral Grip]", "3", "10–12"),
    SeedExercise(4, "Seated Row", "2", "10–12"),
    SeedExercise(4, "Cable Crunches", "3", "12–15", "Abs"),

    // Day 5 — Shoulders & arms
    SeedExercise(5, "DB Shoulder Press", "3", "6–8"),
    SeedExercise(5, "Lateral Raises", "3", "12–15"),
    SeedExercise(5, "Dumbbell Curls", "2", "10–12"),
    SeedExercise(5, "Cable Bicep Curls", "2", "12–15"),
    SeedExercise(5, "Triceps Pushdowns [Bar]", "3", "8–10"),
    SeedExercise(5, "Overhead Rope Extension", "2", "12–15"),

    // Day 6 — Core & conditioning
    SeedExercise(6, "Ab Wheel Rollouts / Plank", "3", "10–12 or 45–60s", "Core"),
    SeedExercise(6, "Russian Twists / Woodchoppers", "3", "12–15 / side", "Core"),
    SeedExercise(6, "Rear Delt Fly [Light Pump]", "3", "15–20"),
    SeedExercise(6, "Light Incline Walk / Cycling", "1", "15–20 min", "Low intensity"),

    // Day 7 — Rest
    SeedExercise(7, "Active recovery, hydration & sleep checklist", "—", "—", "Rest")
)

fun defaultExercises(): List<WorkoutExerciseEntity> {
    val orderByDay = mutableMapOf<Int, Int>()
    return seedExercises.map { seed ->
        val order = orderByDay.getOrDefault(seed.day, 0)
        orderByDay[seed.day] = order + 1
        WorkoutExerciseEntity(
            id = UUID.randomUUID().toString(),
            dayIndex = seed.day,
            name = seed.name,
            sets = seed.sets,
            reps = seed.reps,
            tempo = seed.tempo,
            sortOrder = order
        )
    }
}

fun defaultMeals(): List<DietMealEntity> = listOf(
    DietMealEntity(
        id = UUID.randomUUID().toString(),
        name = "Morning / Pre-Workout",
        items = "1 banana + 10 soaked almonds + 3 walnuts",
        proteinGrams = 5,
        costPaise = 2_000,
        sortOrder = 0
    ),
    DietMealEntity(
        id = UUID.randomUUID().toString(),
        name = "Post-Workout",
        items = "1/2 scoop whey + 60g rolled oats + 1 tbsp flax seeds",
        proteinGrams = 19,
        costPaise = 5_000,
        sortOrder = 1
    ),
    DietMealEntity(
        id = UUID.randomUUID().toString(),
        name = "Lunch",
        items = "3 whole eggs + 150g boiled or air-fried sweet potato",
        proteinGrams = 20,
        costPaise = 4_000,
        sortOrder = 2
    ),
    DietMealEntity(
        id = UUID.randomUUID().toString(),
        name = "Evening Snack",
        items = "1 cup mixed sprouts (moong + chana) + 1 tbsp pumpkin seeds",
        proteinGrams = 12,
        costPaise = 2_500,
        sortOrder = 3
    ),
    DietMealEntity(
        id = UUID.randomUUID().toString(),
        name = "Dinner",
        items = "60g high-protein paneer + veggie stir-fry",
        proteinGrams = 12,
        costPaise = 3_100,
        sortOrder = 4
    )
)
