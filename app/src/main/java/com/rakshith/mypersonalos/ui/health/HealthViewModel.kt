package com.rakshith.mypersonalos.ui.health

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rakshith.mypersonalos.AppPreferences
import com.rakshith.mypersonalos.ui.health.data.DietMealEntity
import com.rakshith.mypersonalos.ui.health.data.WorkoutExerciseEntity
import com.rakshith.mypersonalos.ui.tasks.data.TaskDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

class HealthViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = TaskDatabase.get(application).healthDao()
    private val preferences = AppPreferences(application)

    private val _exercises = mutableStateListOf<HealthExercise>()
    private val _meals = mutableStateListOf<DietMeal>()

    val exercises: List<HealthExercise> get() = _exercises
    val meals: List<DietMeal> get() = _meals

    var foodBudgetPaise by mutableLongStateOf(preferences.foodBudgetPaise)
        private set

    var proteinTargetGrams by mutableIntStateOf(preferences.proteinTargetGrams)
        private set

    /** Set when the user leaves The Forge so the next entry starts collapsed. */
    private var resetExpansionOnNextEntry = false

    fun markWorkoutLeft() {
        resetExpansionOnNextEntry = true
    }

    fun consumeWorkoutReset(): Boolean {
        val value = resetExpansionOnNextEntry
        resetExpansionOnNextEntry = false
        return value
    }

    init {
        viewModelScope.launch {
            dao.observeExercises().collect { rows ->
                _exercises.clear()
                _exercises.addAll(rows.map { it.toModel() })
            }
        }
        viewModelScope.launch {
            dao.observeMeals().collect { rows ->
                _meals.clear()
                _meals.addAll(rows.map { it.toModel() })
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            if (dao.exerciseCount() == 0) dao.saveExercises(defaultExercises())
            if (dao.mealCount() == 0) dao.saveMeals(defaultMeals())
        }
    }

    val weekKey: String get() = currentWeekKey()
    val weekDone: Int get() = exercises.count { it.completedWeek == weekKey }
    val weekTotal: Int get() = exercises.size
    val proteinToday: Int get() = meals
        .filter { it.completedDate == LocalDate.now().toString() }
        .sumOf { it.proteinGrams }
    val plannedMonthlyCostPaise: Long get() = meals.sumOf { it.costPaise } * 30L

    fun toggleExercise(exercise: HealthExercise) {
        val nextWeek = if (exercise.completedWeek == weekKey) null else weekKey
        viewModelScope.launch(Dispatchers.IO) { dao.setExerciseWeek(exercise.id, nextWeek) }
    }

    fun saveExercise(
        existingId: String?,
        dayIndex: Int,
        name: String,
        sets: String,
        reps: String,
        tempo: String
    ) {
        if (name.isBlank()) return
        val existing = _exercises.firstOrNull { it.id == existingId }
        val nextOrder = existing?.sortOrder
            ?: ((_exercises.filter { it.dayIndex == dayIndex }.maxOfOrNull { it.sortOrder } ?: -1) + 1)
        val entity = WorkoutExerciseEntity(
            id = existing?.id ?: UUID.randomUUID().toString(),
            dayIndex = dayIndex.coerceIn(1, 7),
            name = name.trim(),
            sets = sets.trim().ifBlank { "—" },
            reps = reps.trim().ifBlank { "—" },
            tempo = tempo.trim(),
            sortOrder = nextOrder,
            completedWeek = existing?.completedWeek
        )
        viewModelScope.launch(Dispatchers.IO) { dao.saveExercise(entity) }
    }

    fun deleteExercise(id: String) {
        viewModelScope.launch(Dispatchers.IO) { dao.deleteExercise(id) }
    }

    /** One-tap recommended lift, with a duplicate guard. */
    fun addRecommendedExercise(dayIndex: Int, recommendation: RecommendedExercise) {
        val day = dayIndex.coerceIn(1, 7)
        val alreadyThere = _exercises.any {
            it.dayIndex == day && it.name.trim().equals(recommendation.name.trim(), ignoreCase = true)
        }
        if (alreadyThere) return
        saveExercise(
            existingId = null,
            dayIndex = day,
            name = recommendation.name,
            sets = recommendation.sets,
            reps = recommendation.reps,
            tempo = recommendation.tempo
        )
    }

    fun reorderExercises(dayIndex: Int, orderedIds: List<String>) {
        if (orderedIds.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) { dao.reorderExercises(dayIndex, orderedIds) }
    }

    fun resetWeek() {
        viewModelScope.launch(Dispatchers.IO) { dao.resetWeek() }
    }

    fun restoreDefaultWorkout() {
        viewModelScope.launch(Dispatchers.IO) { dao.replaceExercises(defaultExercises()) }
    }

    fun toggleMeal(meal: DietMeal) {
        val today = LocalDate.now().toString()
        val nextDate = if (meal.completedDate == today) null else today
        viewModelScope.launch(Dispatchers.IO) { dao.setMealDate(meal.id, nextDate) }
    }

    fun saveMeal(
        existingId: String?,
        name: String,
        items: String,
        proteinGrams: Int,
        costPaise: Long
    ) {
        if (name.isBlank() || items.isBlank()) return
        val existing = _meals.firstOrNull { it.id == existingId }
        val nextOrder = existing?.sortOrder ?: ((_meals.maxOfOrNull { it.sortOrder } ?: -1) + 1)
        val entity = DietMealEntity(
            id = existing?.id ?: UUID.randomUUID().toString(),
            name = name.trim(),
            items = items.trim(),
            proteinGrams = proteinGrams.coerceIn(0, 200),
            costPaise = costPaise.coerceAtLeast(0L),
            sortOrder = nextOrder,
            completedDate = existing?.completedDate
        )
        viewModelScope.launch(Dispatchers.IO) { dao.saveMeal(entity) }
    }

    fun deleteMeal(id: String) {
        viewModelScope.launch(Dispatchers.IO) { dao.deleteMeal(id) }
    }

    fun updateTargets(proteinGrams: Int, monthlyBudgetPaise: Long) {
        proteinTargetGrams = proteinGrams.coerceIn(30, 150)
        foodBudgetPaise = monthlyBudgetPaise.coerceAtLeast(0L)
        preferences.proteinTargetGrams = proteinTargetGrams
        preferences.foodBudgetPaise = foodBudgetPaise
    }

    /** Re-read targets after a backup restore changes shared preferences. */
    fun reloadTargets() {
        foodBudgetPaise = preferences.foodBudgetPaise
        proteinTargetGrams = preferences.proteinTargetGrams
    }

    fun applyPlan(result: PlanResult) {
        val entities = result.meals.mapIndexed { index, meal ->
            DietMealEntity(
                id = UUID.randomUUID().toString(),
                name = meal.name,
                items = meal.items,
                proteinGrams = meal.proteinGrams,
                costPaise = meal.costPaise,
                sortOrder = index,
                completedDate = null
            )
        }
        viewModelScope.launch(Dispatchers.IO) { dao.replaceMeals(entities) }
    }

    fun restoreDefaultDiet() {
        viewModelScope.launch(Dispatchers.IO) { dao.replaceMeals(defaultMeals()) }
    }

    private fun WorkoutExerciseEntity.toModel() = HealthExercise(
        id = id,
        dayIndex = dayIndex,
        name = name,
        sets = sets,
        reps = reps,
        tempo = tempo,
        sortOrder = sortOrder,
        completedWeek = completedWeek
    )

    private fun DietMealEntity.toModel() = DietMeal(
        id = id,
        name = name,
        items = items,
        proteinGrams = proteinGrams,
        costPaise = costPaise,
        sortOrder = sortOrder,
        completedDate = completedDate
    )
}
