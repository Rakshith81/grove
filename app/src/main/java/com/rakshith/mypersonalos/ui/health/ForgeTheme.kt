package com.rakshith.mypersonalos.ui.health

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

/**
 * The Forge / Fuel palette. Gym & Diet deliberately leaves the light Studio
 * palette: obsidian, charcoal, brushed metal and amber energy, with no green
 * anywhere. All Fitness surfaces use these explicit colours so the screen
 * stays dark even while the rest of the app is in light mode.
 */
object Forge {
    val Obsidian = Color(0xFF07080A)
    val Charcoal = Color(0xFF0E1114)
    val Slate = Color(0xFF15191E)
    val Elev = Color(0xFF1B2026)
    val Panel = Color(0xFF161A1F)
    val Dialog = Color(0xFF14181D)
    val PhaseBody = Color(0xFF0D0F12)

    val Text = Color(0xFFF5F1EA)
    val Title = Color(0xFFF7F3EC)
    val Muted = Color(0xFFA2A9B2)
    val Dim = Color(0xFF7D8590)

    val Amber = Color(0xFFFFB547)
    val AmberHot = Color(0xFFFF8A3D)
    val AmberSoft = Color(0xFFFFC15A)
    val Gold = Color(0xFFFFD37A)
    val Steel = Color(0xFFB4CDE4)
    val AmberInk = Color(0xFF1A1206)
    val Warning = Color(0xFFF0B58A)
    val Danger = Color(0xFFF0B58A)

    val Line = Color(0x17FFFFFF)
    val LineSoft = Color(0x0FFFFFFF)
    val CardBorder = Color(0x13FFFFFF)
    val CardInk = Color(0x9907080A)
    val PanelInk = Color(0x8C07080A)
    val MenuText = Color(0xFFEDE9E2)

    // Text roles used over the illustrated card backgrounds.
    val OnCard = Color(0xFFF5F2EC)
    val OnCardStrong = Color(0xE0F4F1EC)
    val OnCardMeta = Color(0xA6F4F1EC)
    val OnCardSoft = Color(0x8CF4F1EC)
    val OnCardFaint = Color(0x73F4F1EC)
    val OnCardDone = Color(0x8FF4F1EC)
    val OnCardDoneLine = Color(0x6BF4F1EC)
    val OnCardPlaceholder = Color(0x57F4F1EC)
}

/**
 * Condensed athletic display face. Uses Android's bundled Roboto Condensed
 * ("sans-serif-condensed"); falls back to the platform default if a device
 * does not ship it. Body copy and numbers stay on the platform sans.
 */
val ForgeDisplay: FontFamily = FontFamily(
    Font(DeviceFontFamilyName("sans-serif-condensed"), weight = FontWeight.Normal),
    Font(DeviceFontFamilyName("sans-serif-condensed"), weight = FontWeight.Medium),
    Font(DeviceFontFamilyName("sans-serif-condensed"), weight = FontWeight.SemiBold),
    Font(DeviceFontFamilyName("sans-serif-condensed"), weight = FontWeight.Bold),
    Font(DeviceFontFamilyName("sans-serif-condensed"), weight = FontWeight.Black)
)

/** One visual family per training phase (and shared by meals). */
enum class ForgeFamily(
    val key: String,
    val accent: Color,
    val glow: Color
) {
    EMBER("ember", Color(0xFFFFB04A), Color(0x47FFA03C)),
    STEEL("steel", Color(0xFFB4CDE4), Color(0x3896BEE6)),
    BASALT("basalt", Color(0xFFE3A66E), Color(0x3DDC8C50)),
    TITANIUM("titanium", Color(0xFFDCE3EA), Color(0x2ED2DCE8)),
    GOLD("gold", Color(0xFFFFCC63), Color(0x42FFC85A)),
    CARBON("carbon", Color(0xFFFF9360), Color(0x3DFF8250))
}

/** Per-card background recipe: radial glow + angled base gradient. */
data class CardVariant(
    val gx: Float,
    val gy: Float,
    val glow: Color,
    val baseStart: Color,
    val baseEnd: Color,
    val angle: Float
)

private fun v(gx: Int, gy: Int, glow: Long, start: Long, end: Long, angle: Float) = CardVariant(
    gx = gx / 100f,
    gy = gy / 100f,
    glow = Color(glow),
    baseStart = Color(start),
    baseEnd = Color(end),
    angle = angle
)

/** Six gradient variants per family so neighbouring cards never repeat. */
val ForgeFamily.variants: List<CardVariant>
    get() = when (this) {
        ForgeFamily.EMBER -> listOf(
            v(10, 0, 0x4DFFA03CL, 0xFF23130BL, 0xFF0D0C0CL, 118f),
            v(88, 0, 0x42FF8C2DL, 0xFF1C110CL, 0xFF0C0B0CL, 102f),
            v(0, 100, 0x38FFB04AL, 0xFF20130DL, 0xFF0B0B0CL, 62f),
            v(50, -10, 0x3DFFBE5AL, 0xFF1E140EL, 0xFF0B0B0CL, 160f),
            v(100, 100, 0x47D25C22L, 0xFF25150DL, 0xFF0E0D0DL, 300f),
            v(20, 20, 0x42FF9634L, 0xFF1A120EL, 0xFF0A0A0BL, 80f)
        )
        ForgeFamily.STEEL -> listOf(
            v(12, 0, 0x478CB6E0L, 0xFF101A24L, 0xFF0A0D11L, 120f),
            v(90, 0, 0x3DAACCECL, 0xFF0E161EL, 0xFF090C10L, 104f),
            v(0, 100, 0x3D608EBEL, 0xFF121C26L, 0xFF0A0D11L, 60f),
            v(50, -10, 0x33BAD6F2L, 0xFF131B23L, 0xFF0A0C10L, 162f),
            v(100, 100, 0x4D46709AL, 0xFF0F1822L, 0xFF090B0FL, 302f),
            v(20, 20, 0x3D96BEE6L, 0xFF101821L, 0xFF090B0EL, 82f)
        )
        ForgeFamily.BASALT -> listOf(
            v(10, 0, 0x47E09656L, 0xFF1E150FL, 0xFF0C0A0AL, 118f),
            v(88, 0, 0x42CD8044L, 0xFF1B120DL, 0xFF0B0A0AL, 104f),
            v(0, 100, 0x38EEAC6CL, 0xFF20160FL, 0xFF0B0A0AL, 60f),
            v(50, -10, 0x38D6A06EL, 0xFF1A130EL, 0xFF0A0A0AL, 160f),
            v(100, 100, 0x47A85C2EL, 0xFF1D130DL, 0xFF0B0A0AL, 300f),
            v(20, 20, 0x3DE69C5CL, 0xFF19110CL, 0xFF090909L, 80f)
        )
        ForgeFamily.TITANIUM -> listOf(
            v(12, 0, 0x38D6E0ECL, 0xFF171C23L, 0xFF0B0D10L, 120f),
            v(90, 0, 0x2EE8EEF6L, 0xFF141920L, 0xFF0A0C0FL, 104f),
            v(0, 100, 0x3D96A4B6L, 0xFF171D25L, 0xFF0A0C0FL, 60f),
            v(50, -10, 0x33DCE6F2L, 0xFF161B22L, 0xFF0A0C0FL, 162f),
            v(100, 100, 0x47708094L, 0xFF141920L, 0xFF090B0DL, 300f),
            v(20, 20, 0x33CEDAE8L, 0xFF151A21L, 0xFF090B0DL, 82f)
        )
        ForgeFamily.GOLD -> listOf(
            v(10, 0, 0x4DFFCD60L, 0xFF231A0CL, 0xFF0D0B09L, 118f),
            v(88, 0, 0x42FFBE48L, 0xFF1E160BL, 0xFF0C0A09L, 104f),
            v(0, 100, 0x38FFD87CL, 0xFF21180CL, 0xFF0C0A09L, 60f),
            v(50, -10, 0x3DFFE296L, 0xFF1D160CL, 0xFF0B0A09L, 160f),
            v(100, 100, 0x47C48020L, 0xFF20160AL, 0xFF0C0A08L, 300f),
            v(20, 20, 0x3DFFC85AL, 0xFF1B140BL, 0xFF0A0908L, 80f)
        )
        ForgeFamily.CARBON -> listOf(
            v(10, 0, 0x47FF8246L, 0xFF1E1210L, 0xFF0B0A0BL, 118f),
            v(88, 0, 0x3DFF763CL, 0xFF1B110FL, 0xFF0A0A0BL, 104f),
            v(0, 100, 0x3DE66834L, 0xFF1C120FL, 0xFF0A0A0AL, 60f),
            v(50, -10, 0x33FF9C64L, 0xFF19100FL, 0xFF0A0A0AL, 160f),
            v(100, 100, 0x47BE4A24L, 0xFF1D120FL, 0xFF0A0A0AL, 300f),
            v(20, 20, 0x38FF8C50L, 0xFF18100FL, 0xFF090909L, 80f)
        )
    }

/** Phase header artwork: two radial glows over a three-stop angled base. */
data class PhaseBackdrop(
    val angle: Float,
    val base: List<Pair<Float, Color>>,
    val glowA: Color,
    val ax: Float,
    val ay: Float,
    val glowB: Color,
    val bx: Float,
    val by: Float
)

val ForgeFamily.phaseBackdrop: PhaseBackdrop
    get() = when (this) {
        ForgeFamily.EMBER -> PhaseBackdrop(
            132f,
            listOf(0f to Color(0xFF26140A), 0.52f to Color(0xFF140E0C), 1f to Color(0xFF09090B)),
            Color(0x75FF9630), 0.88f, -0.06f,
            Color(0x4DB44014), 0.04f, 1.04f
        )
        ForgeFamily.STEEL -> PhaseBackdrop(
            135f,
            listOf(0f to Color(0xFF0D1722), 0.55f to Color(0xFF0C1117), 1f to Color(0xFF08090C)),
            Color(0x5C7EAAD6), 0.92f, 0f,
            Color(0x57284868), 0f, 1f
        )
        ForgeFamily.BASALT -> PhaseBackdrop(
            135f,
            listOf(0f to Color(0xFF1C130D), 0.55f to Color(0xFF110D0B), 1f to Color(0xFF090909)),
            Color(0x57E09656), 0.86f, 0f,
            Color(0x52783E20), 0f, 1f
        )
        ForgeFamily.TITANIUM -> PhaseBackdrop(
            135f,
            listOf(0f to Color(0xFF171B21), 0.55f to Color(0xFF101318), 1f to Color(0xFF090A0C)),
            Color(0x42D6E0EC), 0.88f, -0.04f,
            Color(0x47586678), 0f, 1f
        )
        ForgeFamily.GOLD -> PhaseBackdrop(
            135f,
            listOf(0f to Color(0xFF211809), 0.55f to Color(0xFF130F0B), 1f to Color(0xFF09090A)),
            Color(0x66FFC850), 0.88f, -0.04f,
            Color(0x4D966018), 0f, 1f
        )
        ForgeFamily.CARBON -> PhaseBackdrop(
            135f,
            listOf(0f to Color(0xFF1B1110), 0.55f to Color(0xFF110E0E), 1f to Color(0xFF09090A)),
            Color(0x57FF7C42), 0.88f, -0.04f,
            Color(0x4D6E3424), 0f, 1f
        )
    }

/** The six training phases. Day 7 recovery stays outside this list. */
data class ForgePhase(
    val number: Int,
    val day: Int,
    val family: ForgeFamily,
    val title: String,
    val focus: String
)

val ForgePhases = listOf(
    ForgePhase(1, 1, ForgeFamily.EMBER, "Push", "Chest · Shoulders · Triceps"),
    ForgePhase(2, 2, ForgeFamily.STEEL, "Pull", "Back · Rear delts · Biceps · Abs"),
    ForgePhase(3, 3, ForgeFamily.BASALT, "Legs", "Hamstrings · Quads · Glutes · Calves"),
    ForgePhase(4, 4, ForgeFamily.TITANIUM, "Upper Body", "Chest · Back · Abs"),
    ForgePhase(5, 5, ForgeFamily.GOLD, "Shoulders & Arms", "Delts · Biceps · Triceps"),
    ForgePhase(6, 6, ForgeFamily.CARBON, "Core & Conditioning", "Abs · Weak-point touch-up · Engine")
)

fun phaseForDay(dayIndex: Int): ForgePhase? = ForgePhases.firstOrNull { it.day == dayIndex }

const val RECOVERY_EXERCISE_NAME = "Active recovery, hydration & sleep checklist"
const val RECOVERY_META = "Hydrate · walk easy · sleep 7–8 h"

/** Glyph keys, drawn as custom line icons in ForgeIcons. */
enum class ForgeGlyph {
    DUMBBELL, CABLE, MACHINE, BARBELL, BODYWEIGHT, CARDIO, RECOVERY,
    SUNRISE, BOLT, FLAME, SEEDS, MOON
}

private val seededGlyphs = mapOf(
    "Incline DB Press" to ForgeGlyph.DUMBBELL,
    "Chest Press Machine / Cable Fly" to ForgeGlyph.CABLE,
    "Machine Shoulder Press" to ForgeGlyph.MACHINE,
    "DB Lateral Raises" to ForgeGlyph.DUMBBELL,
    "Cable Triceps Pushdown" to ForgeGlyph.CABLE,
    "Lat Pulldown" to ForgeGlyph.CABLE,
    "Chest-Supported Row" to ForgeGlyph.MACHINE,
    "Seated Row" to ForgeGlyph.CABLE,
    "Rear Delt Fly" to ForgeGlyph.DUMBBELL,
    "Incline DB Curls" to ForgeGlyph.DUMBBELL,
    "Hanging Leg Raises" to ForgeGlyph.BODYWEIGHT,
    "Hamstring Curl" to ForgeGlyph.MACHINE,
    "Front Squat / Hack Squat" to ForgeGlyph.BARBELL,
    "Leg Press" to ForgeGlyph.MACHINE,
    "Leg Extension" to ForgeGlyph.MACHINE,
    "Standing / Seated Calf Raise" to ForgeGlyph.MACHINE,
    "Flat DB Press / Incline Press" to ForgeGlyph.DUMBBELL,
    "Cable Chest Fly" to ForgeGlyph.CABLE,
    "Lat Pulldown [Neutral Grip]" to ForgeGlyph.CABLE,
    "Cable Crunches" to ForgeGlyph.CABLE,
    "DB Shoulder Press" to ForgeGlyph.DUMBBELL,
    "Lateral Raises" to ForgeGlyph.DUMBBELL,
    "Dumbbell Curls" to ForgeGlyph.DUMBBELL,
    "Cable Bicep Curls" to ForgeGlyph.CABLE,
    "Triceps Pushdowns [Bar]" to ForgeGlyph.CABLE,
    "Overhead Rope Extension" to ForgeGlyph.CABLE,
    "Ab Wheel Rollouts / Plank" to ForgeGlyph.BODYWEIGHT,
    "Russian Twists / Woodchoppers" to ForgeGlyph.BODYWEIGHT,
    "Rear Delt Fly [Light Pump]" to ForgeGlyph.DUMBBELL,
    "Light Incline Walk / Cycling" to ForgeGlyph.CARDIO,
    "Flat DB Press" to ForgeGlyph.DUMBBELL,
    "Front Squat" to ForgeGlyph.BARBELL,
    "Hack Squat" to ForgeGlyph.MACHINE,
    "Standing Calf Raise" to ForgeGlyph.MACHINE,
    "Triceps Pushdowns" to ForgeGlyph.CABLE,
    "Ab Wheel Rollouts" to ForgeGlyph.BODYWEIGHT,
    "Plank" to ForgeGlyph.BODYWEIGHT,
    "Russian Twists" to ForgeGlyph.BODYWEIGHT,
    "Woodchoppers" to ForgeGlyph.CABLE,
    "Incline Walk" to ForgeGlyph.CARDIO,
    "Cycling" to ForgeGlyph.CARDIO,
    "Walking" to ForgeGlyph.CARDIO,
    "Light stretching" to ForgeGlyph.RECOVERY,
    RECOVERY_EXERCISE_NAME to ForgeGlyph.RECOVERY
)

fun exerciseGlyph(name: String): ForgeGlyph {
    seededGlyphs[name]?.let { return it }
    val n = name.lowercase()
    return when {
        "recovery" in n || "stretch" in n || "mobility" in n || "rest day" in n -> ForgeGlyph.RECOVERY
        "cable" in n || "pulldown" in n || "pushdown" in n || "rope" in n ||
            "fly" in n || "flye" in n -> ForgeGlyph.CABLE
        "leg extension" in n || "leg curl" in n || "hamstring" in n || "calf" in n -> ForgeGlyph.MACHINE
        "machine" in n || ("press" in n && "db" !in n && "dumbbell" !in n && "bench" !in n) -> ForgeGlyph.MACHINE
        "barbell" in n || "squat" in n || "deadlift" in n -> ForgeGlyph.BARBELL
        "run" in n || "walk" in n || "cycl" in n || "bike" in n || "cardio" in n ||
            "treadmill" in n || "jump rope" in n -> ForgeGlyph.CARDIO
        "plank" in n || "push-up" in n || "pushup" in n || "pull-up" in n || "pullup" in n ||
            "crunch" in n || "twist" in n || "ab " in n || "bodyweight" in n -> ForgeGlyph.BODYWEIGHT
        else -> ForgeGlyph.DUMBBELL
    }
}

/**
 * Exercise name -> one or two drawn scene keys. Combination lifts carry two
 * scenes so their card shows both pictures side by side.
 */
val ExerciseArtKeys: Map<String, List<String>> = mapOf(
    "Incline DB Press" to listOf("incline_db_press"),
    "Chest Press Machine / Cable Fly" to listOf("chest_press_machine", "cable_fly"),
    "Machine Shoulder Press" to listOf("machine_shoulder_press"),
    "DB Lateral Raises" to listOf("lateral_raise"),
    "Cable Triceps Pushdown" to listOf("triceps_pushdown"),
    "Lat Pulldown" to listOf("lat_pulldown"),
    "Chest-Supported Row" to listOf("chest_supported_row"),
    "Seated Row" to listOf("seated_row"),
    "Rear Delt Fly" to listOf("rear_delt_fly"),
    "Incline DB Curls" to listOf("incline_db_curl"),
    "Hanging Leg Raises" to listOf("hanging_leg_raise"),
    "Hamstring Curl" to listOf("hamstring_curl"),
    "Front Squat / Hack Squat" to listOf("front_squat", "hack_squat"),
    "Leg Press" to listOf("leg_press"),
    "Leg Extension" to listOf("leg_extension"),
    "Standing / Seated Calf Raise" to listOf("standing_calf_raise", "seated_calf_raise"),
    "Flat DB Press / Incline Press" to listOf("flat_db_press", "incline_press"),
    "Cable Chest Fly" to listOf("cable_fly"),
    "Lat Pulldown [Neutral Grip]" to listOf("lat_pulldown"),
    "Cable Crunches" to listOf("cable_crunch"),
    "DB Shoulder Press" to listOf("db_shoulder_press"),
    "Lateral Raises" to listOf("lateral_raise"),
    "Dumbbell Curls" to listOf("db_curl"),
    "Cable Bicep Curls" to listOf("cable_bicep_curl"),
    "Triceps Pushdowns [Bar]" to listOf("triceps_pushdown"),
    "Overhead Rope Extension" to listOf("overhead_rope_extension"),
    "Ab Wheel Rollouts / Plank" to listOf("ab_wheel", "plank"),
    "Russian Twists / Woodchoppers" to listOf("russian_twist", "woodchopper"),
    "Rear Delt Fly [Light Pump]" to listOf("rear_delt_fly"),
    "Light Incline Walk / Cycling" to listOf("incline_walk", "cycling"),
    "Flat DB Press" to listOf("flat_db_press"),
    "Front Squat" to listOf("front_squat"),
    "Hack Squat" to listOf("hack_squat"),
    "Standing Calf Raise" to listOf("standing_calf_raise"),
    "Triceps Pushdowns" to listOf("triceps_pushdown"),
    "Ab Wheel Rollouts" to listOf("ab_wheel"),
    "Plank" to listOf("plank"),
    "Russian Twists" to listOf("russian_twist"),
    "Woodchoppers" to listOf("woodchopper"),
    "Incline Walk" to listOf("incline_walk"),
    "Cycling" to listOf("cycling"),
    "Walking" to listOf("incline_walk"),
    "Light stretching" to listOf("recovery"),
    RECOVERY_EXERCISE_NAME to listOf("recovery")
)

private fun singleArtKey(raw: String): String? {
    val n = raw.lowercase()
    return when {
        "recovery" in n || "stretch" in n || "sleep" in n || "mobility" in n || "rest" in n -> "recovery"
        "plank" in n -> "plank"
        "ab wheel" in n || "rollout" in n -> "ab_wheel"
        "russian" in n -> "russian_twist"
        "woodchop" in n -> "woodchopper"
        "walk" in n -> "incline_walk"
        "cycl" in n || "bike" in n -> "cycling"
        "pulldown" in n || "pull-up" in n || "pullup" in n || "pull up" in n -> "lat_pulldown"
        "chest press" in n -> "chest_press_machine"
        "fly" in n || "flye" in n -> "cable_fly"
        "lateral" in n -> "lateral_raise"
        "rear delt" in n || "reverse fly" in n -> "rear_delt_fly"
        "pushdown" in n -> "triceps_pushdown"
        ("overhead" in n && "extension" in n) || "rope" in n -> "overhead_rope_extension"
        "leg raise" in n || "hanging" in n -> "hanging_leg_raise"
        "crunch" in n -> "cable_crunch"
        "calf" in n -> "standing_calf_raise"
        "leg extension" in n -> "leg_extension"
        "leg press" in n -> "leg_press"
        "squat" in n -> "front_squat"
        "hamstring" in n || ("curl" in n && "leg" in n) -> "hamstring_curl"
        "incline" in n && "press" in n -> "incline_db_press"
        "shoulder press" in n -> "db_shoulder_press"
        "row" in n -> "seated_row"
        "incline" in n && "curl" in n -> "incline_db_curl"
        "cable" in n && "curl" in n -> "cable_bicep_curl"
        "curl" in n -> "db_curl"
        "press" in n -> "flat_db_press"
        else -> null
    }
}

/** Up to two scene keys for any exercise name (exact match first, keywords after). */
fun exerciseArtKeys(name: String): List<String> {
    ExerciseArtKeys[name]?.let { return it }
    val parts = name.split("/", "&", " and ").map { it.trim() }.filter { it.isNotEmpty() }
    val found = parts.mapNotNull { singleArtKey(it) }.distinct()
    if (found.isNotEmpty()) return found.take(2)
    return singleArtKey(name)?.let { listOf(it) } ?: emptyList()
}

/** Meal look: palette family, glyph, food scene and variant. */
data class MealLook(
    val family: ForgeFamily,
    val glyph: ForgeGlyph,
    val artKey: String,
    val variant: Int
)

private val mealPresets = mapOf(
    "Morning / Pre-Workout" to MealLook(ForgeFamily.GOLD, ForgeGlyph.SUNRISE, "meal_morning", 0),
    "Post-Workout" to MealLook(ForgeFamily.EMBER, ForgeGlyph.BOLT, "meal_post", 1),
    "Lunch" to MealLook(ForgeFamily.BASALT, ForgeGlyph.FLAME, "meal_lunch", 2),
    "Evening Snack" to MealLook(ForgeFamily.GOLD, ForgeGlyph.SEEDS, "meal_snack", 3),
    "Dinner" to MealLook(ForgeFamily.EMBER, ForgeGlyph.MOON, "meal_dinner", 4)
)

private val mealFamilies = listOf(ForgeFamily.GOLD, ForgeFamily.EMBER, ForgeFamily.BASALT)
private val mealGlyphs = listOf(ForgeGlyph.SUNRISE, ForgeGlyph.BOLT, ForgeGlyph.FLAME, ForgeGlyph.SEEDS, ForgeGlyph.MOON)
private val mealSceneKeys = listOf("meal_morning", "meal_post", "meal_lunch", "meal_snack", "meal_dinner")

/** Every meal, default or custom, gets a food picture and a matching palette. */
fun mealLook(name: String, sortOrder: Int): MealLook {
    mealPresets[name.trim()]?.let { return it }
    val n = name.lowercase()
    val index = when {
        "morning" in n || "breakfast" in n || "pre" in n -> 0
        "post" in n || "workout" in n || "shake" in n -> 1
        "lunch" in n -> 2
        "snack" in n || "evening" in n -> 3
        "dinner" in n || "night" in n -> 4
        else -> Math.floorMod(sortOrder, 5)
    }
    return MealLook(
        family = mealFamilies[index % mealFamilies.size],
        glyph = mealGlyphs[index],
        artKey = mealSceneKeys[index],
        variant = Math.floorMod(sortOrder, 6)
    )
}

/** Bundled offline photo for a lift or meal scene key. */
fun forgeArtRes(key: String): Int? = ForgeArtResources[key]
