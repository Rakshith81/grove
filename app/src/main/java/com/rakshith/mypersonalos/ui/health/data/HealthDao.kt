package com.rakshith.mypersonalos.ui.health.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthDao {
    @Query("SELECT * FROM workout_exercises ORDER BY dayIndex ASC, sortOrder ASC, name COLLATE NOCASE ASC")
    fun observeExercises(): Flow<List<WorkoutExerciseEntity>>

    @Query("SELECT * FROM workout_exercises")
    suspend fun getAllExercises(): List<WorkoutExerciseEntity>

    @Upsert
    suspend fun saveExercise(exercise: WorkoutExerciseEntity)

    @Upsert
    suspend fun saveExercises(exercises: List<WorkoutExerciseEntity>)

    @Query("DELETE FROM workout_exercises WHERE id = :id")
    suspend fun deleteExercise(id: String)

    @Query("DELETE FROM workout_exercises")
    suspend fun deleteAllExercises()

    @Query("UPDATE workout_exercises SET completedWeek = :week WHERE id = :id")
    suspend fun setExerciseWeek(id: String, week: String?)

    @Query("UPDATE workout_exercises SET completedWeek = NULL")
    suspend fun resetWeek()

    @Query("UPDATE workout_exercises SET sortOrder = :sortOrder WHERE id = :id AND dayIndex = :dayIndex")
    suspend fun setExerciseSortOrder(id: String, dayIndex: Int, sortOrder: Int)

    /** Persist a phase's new order as 0..n-1 in one transaction. */
    @Transaction
    suspend fun reorderExercises(dayIndex: Int, orderedIds: List<String>) {
        orderedIds.forEachIndexed { index, id ->
            setExerciseSortOrder(id, dayIndex, index)
        }
    }

    @Query("SELECT COUNT(*) FROM workout_exercises")
    suspend fun exerciseCount(): Int

    @Transaction
    suspend fun replaceExercises(exercises: List<WorkoutExerciseEntity>) {
        deleteAllExercises()
        saveExercises(exercises)
    }

    @Query("SELECT * FROM diet_meals ORDER BY sortOrder ASC, name COLLATE NOCASE ASC")
    fun observeMeals(): Flow<List<DietMealEntity>>

    @Query("SELECT * FROM diet_meals")
    suspend fun getAllMeals(): List<DietMealEntity>

    @Upsert
    suspend fun saveMeal(meal: DietMealEntity)

    @Upsert
    suspend fun saveMeals(meals: List<DietMealEntity>)

    @Query("DELETE FROM diet_meals WHERE id = :id")
    suspend fun deleteMeal(id: String)

    @Query("DELETE FROM diet_meals")
    suspend fun deleteAllMeals()

    @Query("UPDATE diet_meals SET completedDate = :date WHERE id = :id")
    suspend fun setMealDate(id: String, date: String?)

    @Query("SELECT COUNT(*) FROM diet_meals")
    suspend fun mealCount(): Int

    @Transaction
    suspend fun replaceMeals(meals: List<DietMealEntity>) {
        deleteAllMeals()
        saveMeals(meals)
    }

    /** Replace the whole workout + diet plan when a backup is restored. */
    @Transaction
    suspend fun replaceAll(exercises: List<WorkoutExerciseEntity>, meals: List<DietMealEntity>) {
        deleteAllExercises()
        deleteAllMeals()
        saveExercises(exercises)
        saveMeals(meals)
    }
}
