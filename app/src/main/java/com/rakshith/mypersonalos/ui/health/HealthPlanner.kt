package com.rakshith.mypersonalos.ui.health

import kotlin.math.abs

/**
 * A small deterministic plan builder. It runs entirely on the device from a
 * fixed food catalogue: no model, no network, no hidden service. The user can
 * adjust the target protein and monthly budget and apply the result.
 */
data class PlanTargets(val proteinGrams: Int, val monthlyBudgetPaise: Long)

data class PlanMealSpec(
    val name: String,
    val items: String,
    val proteinGrams: Int,
    val costPaise: Long
)

data class PlanResult(
    val meals: List<PlanMealSpec>,
    val totalProtein: Int,
    val dailyCostPaise: Long,
    val monthlyCostPaise: Long,
    val withinBudget: Boolean
)

private data class MealOption(val items: String, val protein: Int, val costPaise: Long)

private data class MealSlot(val name: String, val options: List<MealOption>)

private val mealSlots = listOf(
    MealSlot(
        "Morning / Pre-Workout",
        listOf(
            MealOption("1 banana + 10 soaked almonds + 3 walnuts", 5, 2_000),
            MealOption("200g Greek yogurt + 1 banana + 1 tbsp pumpkin seeds", 18, 4_500),
            MealOption("2 boiled eggs + 1 banana", 13, 3_000)
        )
    ),
    MealSlot(
        "Post-Workout",
        listOf(
            MealOption("1/2 scoop whey + 60g rolled oats + 1 tbsp flax seeds", 19, 5_000),
            MealOption("1/2 scoop whey + 1 banana", 14, 4_000),
            MealOption("60g rolled oats + 1 tbsp peanut butter", 10, 2_200)
        )
    ),
    MealSlot(
        "Lunch",
        listOf(
            MealOption("3 whole eggs + 150g boiled or air-fried sweet potato", 20, 4_000),
            MealOption("80g high-protein paneer + 150g sweet potato", 18, 5_000),
            MealOption("50g soya chunks + mixed vegetables", 26, 3_500)
        )
    ),
    MealSlot(
        "Evening Snack",
        listOf(
            MealOption("1 cup mixed sprouts (moong + chana) + 1 tbsp pumpkin seeds", 12, 2_500),
            MealOption("40g roasted chana + green tea", 8, 1_500),
            MealOption("150g Greek yogurt + 1 tsp chia seeds", 10, 3_000)
        )
    ),
    MealSlot(
        "Dinner",
        listOf(
            MealOption("60g high-protein paneer + veggie stir-fry", 12, 3_100),
            MealOption("100g high-protein paneer + veggie stir-fry", 18, 5_000),
            MealOption("150g tofu + veggie stir-fry", 16, 3_500)
        )
    )
)

fun parsePlanRequest(
    input: String,
    fallbackProtein: Int,
    fallbackBudgetPaise: Long
): PlanTargets {
    val protein = Regex("""(\d{2,3})\s*g\b""", RegexOption.IGNORE_CASE)
        .findAll(input)
        .mapNotNull { it.groupValues[1].toIntOrNull() }
        .firstOrNull { it in 40..150 }
        ?: fallbackProtein

    val rupeeValues = Regex("""(?:₹|rs\.?|inr)?\s*([0-9][0-9,]{2,7})""", RegexOption.IGNORE_CASE)
        .findAll(input)
        .mapNotNull { it.groupValues[1].replace(",", "").toLongOrNull() }
        .filter { it >= 500L }
        .toList()
    val budgetPaise = rupeeValues.maxOrNull()?.times(100L) ?: fallbackBudgetPaise

    return PlanTargets(
        proteinGrams = protein.coerceIn(40, 150),
        monthlyBudgetPaise = budgetPaise.coerceIn(100_000L, 10_000_000L)
    )
}

fun buildDietPlan(targetProtein: Int, monthlyBudgetPaise: Long): PlanResult {
    val dailyBudget = monthlyBudgetPaise / 30
    var best: List<MealOption>? = null
    var bestScore = Long.MAX_VALUE
    var bestProtein = 0
    var bestCost = 0L
    var bestWithinBudget = false

    fun consider(protein: Int, cost: Long, choices: List<MealOption>, withinBudget: Boolean) {
        val score = abs(protein - targetProtein) * 10_000L + cost
        if (score < bestScore) {
            bestScore = score
            best = choices.toList()
            bestProtein = protein
            bestCost = cost
            bestWithinBudget = withinBudget
        }
    }

    fun search(index: Int, protein: Int, cost: Long, choices: MutableList<MealOption>, withinBudget: Boolean) {
        if (index == mealSlots.size) {
            consider(protein, cost, choices, withinBudget)
            return
        }
        for (option in mealSlots[index].options) {
            val nextCost = cost + option.costPaise
            choices.add(option)
            search(index + 1, protein + option.protein, nextCost, choices, withinBudget)
            choices.removeAt(choices.lastIndex)
        }
    }

    // Prefer combinations that fit the daily budget. If nothing fits, fall back
    // to the closest protein match so the screen always produces a usable plan.
    val fitting = mutableListOf<MealOption>()
    run {
        fun searchFitting(index: Int, protein: Int, cost: Long, choices: MutableList<MealOption>) {
            if (index == mealSlots.size) {
                if (cost <= dailyBudget) consider(protein, cost, choices, true)
                return
            }
            for (option in mealSlots[index].options) {
                val nextCost = cost + option.costPaise
                if (nextCost > dailyBudget) continue
                choices.add(option)
                searchFitting(index + 1, protein + option.protein, nextCost, choices)
                choices.removeAt(choices.lastIndex)
            }
        }
        searchFitting(0, 0, 0L, fitting)
    }
    if (best == null) search(0, 0, 0L, mutableListOf(), false)

    val chosen = best ?: mealSlots.map { it.options.first() }
    val monthly = bestCost * 30
    return PlanResult(
        meals = mealSlots.mapIndexed { index, slot ->
            val option = chosen[index]
            PlanMealSpec(slot.name, option.items, option.protein, option.costPaise)
        },
        totalProtein = bestProtein,
        dailyCostPaise = bestCost,
        monthlyCostPaise = monthly,
        withinBudget = bestWithinBudget
    )
}
