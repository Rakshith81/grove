package com.rakshith.mypersonalos.ui.health

/** One-tap exercise suggestion with sensible defaults for a training phase. */
data class RecommendedExercise(
    val name: String,
    val sets: String,
    val reps: String,
    val tempo: String
)

/**
 * Curated quick-add catalogue. Every recommendation uses a lift whose photo
 * resolves through [exerciseArtKeys], so a new card never appears art-less.
 * Kept in one place so the picker, tests and any future exercise library agree.
 */
object ExerciseCatalog {
    private val byDay: Map<Int, List<RecommendedExercise>> = mapOf(
        1 to listOf(
            recommended("Flat DB Press", "3", "8–10"),
            recommended("Incline DB Press", "3", "8–10"),
            recommended("Cable Chest Fly", "3", "12–15", "2:1:2:1"),
            recommended("DB Shoulder Press", "3", "8–10"),
            recommended("Lateral Raises", "3", "12–15", "2:1:2:1"),
            recommended("Overhead Rope Extension", "3", "12–15", "2:1:2:1")
        ),
        2 to listOf(
            recommended("Lat Pulldown", "3", "8–10"),
            recommended("Seated Row", "3", "10–12"),
            recommended("Chest-Supported Row", "3", "8–10"),
            recommended("Rear Delt Fly", "3", "12–15", "2:1:2:1"),
            recommended("Incline DB Curls", "3", "10–12"),
            recommended("Cable Bicep Curls", "3", "12–15", "2:1:2:1")
        ),
        3 to listOf(
            recommended("Front Squat", "3", "6–8"),
            recommended("Hack Squat", "3", "8–10"),
            recommended("Leg Press", "3", "10–12"),
            recommended("Leg Extension", "3", "12–15", "2:1:2:1"),
            recommended("Hamstring Curl", "3", "10–12"),
            recommended("Standing Calf Raise", "4", "12–15")
        ),
        4 to listOf(
            recommended("Incline DB Press", "3", "8–10"),
            recommended("Flat DB Press", "3", "8–10"),
            recommended("Lat Pulldown", "3", "10–12"),
            recommended("Seated Row", "3", "10–12"),
            recommended("Cable Chest Fly", "3", "12–15", "2:1:2:1"),
            recommended("Cable Crunches", "3", "12–15", "Abs")
        ),
        5 to listOf(
            recommended("DB Shoulder Press", "3", "8–10"),
            recommended("Lateral Raises", "3", "12–15", "2:1:2:1"),
            recommended("Dumbbell Curls", "3", "10–12"),
            recommended("Cable Bicep Curls", "3", "12–15"),
            recommended("Triceps Pushdowns", "3", "10–12"),
            recommended("Overhead Rope Extension", "3", "12–15")
        ),
        6 to listOf(
            recommended("Ab Wheel Rollouts", "3", "10–12", "Core"),
            recommended("Plank", "3", "45–60s", "Core"),
            recommended("Russian Twists", "3", "12–15 / side", "Core"),
            recommended("Woodchoppers", "3", "12–15 / side", "Core"),
            recommended("Incline Walk", "1", "15–20 min", "Low intensity"),
            recommended("Cycling", "1", "15–20 min", "Low intensity")
        ),
        7 to listOf(
            recommended(RECOVERY_EXERCISE_NAME, "—", "—", "Rest"),
            recommended("Walking", "1", "15–20 min", "Rest"),
            recommended("Light stretching", "1", "10–15 min", "Rest")
        )
    )

    fun forDay(dayIndex: Int): List<RecommendedExercise> = byDay[dayIndex].orEmpty()

    private fun recommended(
        name: String,
        sets: String,
        reps: String,
        tempo: String = "3:1:2:1"
    ) = RecommendedExercise(name, sets, reps, tempo)
}
