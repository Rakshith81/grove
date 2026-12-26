package com.rakshith.mypersonalos.backup

import android.content.Context
import com.rakshith.mypersonalos.AppPreferences
import com.rakshith.mypersonalos.ThemeMode
import com.rakshith.mypersonalos.ui.health.data.DietMealEntity
import com.rakshith.mypersonalos.ui.health.data.WorkoutExerciseEntity
import com.rakshith.mypersonalos.ui.money.data.FinanceDatabase
import com.rakshith.mypersonalos.ui.money.data.InvestmentContributionEntity
import com.rakshith.mypersonalos.ui.money.data.MoneyTransactionEntity
import com.rakshith.mypersonalos.ui.money.data.MonthlyBudgetEntity
import com.rakshith.mypersonalos.ui.gym.DEFAULT_GYM_TARGET
import com.rakshith.mypersonalos.ui.gym.normalizeGymTarget
import com.rakshith.mypersonalos.ui.tasks.data.GymSessionEntity
import com.rakshith.mypersonalos.ui.tasks.data.GymSettingsEntity
import com.rakshith.mypersonalos.ui.tasks.data.HabitCheckInEntity
import com.rakshith.mypersonalos.ui.tasks.data.HabitEntity
import com.rakshith.mypersonalos.ui.tasks.data.LifeRecordEntity
import com.rakshith.mypersonalos.ui.tasks.data.TaskDatabase
import com.rakshith.mypersonalos.ui.tasks.data.TaskEntity
import com.rakshith.mypersonalos.ui.tasks.data.TaskNoteEntity
import com.rakshith.mypersonalos.ui.tasks.TaskReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/**
 * Plain-JSON backup of every local record and the small preference set.
 *
 * The file is deliberately human-readable and contains finance details, so the
 * UI warns that it should be stored somewhere private. Restoring replaces all
 * current data; everything is parsed before any row is touched so a malformed
 * file cannot leave the database half-emptied.
 */
object GroveBackup {
    const val FORMAT = "grove-backup"
    /** Version 3 adds gym sessions and the shared weekly target; older backups still restore. */
    const val VERSION = 3

    data class Summary(
        val transactions: Int,
        val investments: Int,
        val tasks: Int,
        val habits: Int,
        val notes: Int,
        val exercises: Int,
        val meals: Int,
        val gymSessions: Int = 0
    )

    suspend fun export(context: Context): String = withContext(Dispatchers.IO) {
        val finance = FinanceDatabase.getInstance(context).financeDao()
        val database = TaskDatabase.get(context)
        val taskDao = database.taskDao()
        val healthDao = database.healthDao()
        val preferences = AppPreferences(context)

        val transactions = finance.getAllTransactions()
        val investments = finance.getAllInvestments()
        val budgets = finance.getAllBudgets()

        JSONObject()
            .put("format", FORMAT)
            .put("version", VERSION)
            .put("exportedAtMillis", System.currentTimeMillis())
            .put(
                "preferences",
                JSONObject()
                    .put("displayName", preferences.displayName)
                    .put("themeMode", preferences.themeMode.name)
                    .put("balanceHidden", preferences.balanceHidden)
                    .put("foodBudgetPaise", preferences.foodBudgetPaise)
                    .put("proteinTargetGrams", preferences.proteinTargetGrams)
                    .put("arenaF1SoundEnabled", preferences.arenaF1SoundEnabled)
            )
            .put(
                "money",
                JSONObject()
                    .put("transactions", transactions.toJsonArray { it.toJson() })
                    .put("investments", investments.toJsonArray { it.toJson() })
                    .put("budgets", budgets.toJsonArray { it.toJson() })
            )
            .put(
                "tasks",
                JSONObject()
                    .put("tasks", taskDao.getAllTasks().toJsonArray { it.toJson() })
                    .put("habits", taskDao.getAllHabits().toJsonArray { it.toJson() })
                    .put("checkIns", taskDao.getAllCheckIns().toJsonArray { it.toJson() })
                    .put("notes", taskDao.getAllNotes().toJsonArray { it.toJson() })
                    .put("lifeRecords", taskDao.getAllLifeRecords().toJsonArray { it.toJson() })
            )
            .put(
                "health",
                JSONObject()
                    .put("exercises", healthDao.getAllExercises().toJsonArray { it.toJson() })
                    .put("meals", healthDao.getAllMeals().toJsonArray { it.toJson() })
            )
            .put(
                "gym",
                JSONObject()
                    .put("sessions", taskDao.getAllGymSessions().toJsonArray { it.toJson() })
                    .put("weeklyTarget", taskDao.getGymSettings()?.weeklyTarget ?: DEFAULT_GYM_TARGET)
            )
            .toString(2)
    }

    suspend fun restore(context: Context, json: String): Summary = withContext(Dispatchers.IO) {
        val root = JSONObject(json)
        require(root.optString("format") == FORMAT) { "This is not an Aranya backup file." }
        val version = root.optInt("version", 0)
        require(version in 1..VERSION) { "This backup was made by a newer version of Aranya." }

        val preferencesJson = root.optJSONObject("preferences")
        val money = root.optJSONObject("money") ?: JSONObject()
        val tasks = root.optJSONObject("tasks") ?: JSONObject()
        val health = root.optJSONObject("health") ?: JSONObject()

        // Parse everything up front. Any malformed row aborts before writing.
        val transactions = money.objects("transactions") { it.toTransaction() }
        val investments = money.objects("investments") { it.toInvestment() }
        val budgets = money.objects("budgets") { it.toBudget() }
        val taskRows = tasks.objects("tasks") { it.toTask() }
        val habits = tasks.objects("habits") { it.toHabit() }
        val checkIns = tasks.objects("checkIns") { it.toCheckIn() }
        val notes = tasks.objects("notes") { it.toNote() }
        val lifeRecords = tasks.objects("lifeRecords") { it.toLifeRecord() }
        // Old backups may still carry a "chatMessages" array from the removed
        // Assistant; it is intentionally ignored instead of failing the restore.
        val exercises = health.objects("exercises") { it.toExercise() }
        val meals = health.objects("meals") { it.toMeal() }
        val gym = root.optJSONObject("gym") ?: JSONObject()
        val gymSessions = gym.objects("sessions") { it.toGymSession() }
        val gymSettings = if (gym.has("weeklyTarget")) {
            GymSettingsEntity(weeklyTarget = normalizeGymTarget(gym.optInt("weeklyTarget", DEFAULT_GYM_TARGET)))
        } else {
            null
        }

        val financeDatabase = FinanceDatabase.getInstance(context)
        financeDatabase.financeDao().replaceAll(transactions, investments, budgets)

        val database = TaskDatabase.get(context)
        val previousTasks = database.taskDao().getAllTasks()
        database.taskDao().replaceAll(taskRows, habits, checkIns, notes, lifeRecords)
        database.healthDao().replaceAll(exercises, meals)
        database.taskDao().replaceGymData(gymSessions, gymSettings)

        // Rebuild alarms so notifications match the restored schedule instead of
        // the records that were just removed.
        previousTasks.forEach { TaskReminderScheduler.cancel(context, it.id) }
        taskRows.filter { it.reminderEnabled && !it.isCompleted }
            .forEach { TaskReminderScheduler.schedule(context, it) }

        preferencesJson?.let { prefs ->
            if (prefs.has("displayName")) {
                val name = prefs.optString("displayName").trim()
                if (name.isNotEmpty()) AppPreferences(context).displayName = name
            }
            if (prefs.has("themeMode")) {
                AppPreferences(context).themeMode = ThemeMode.from(prefs.optString("themeMode"))
            }
            if (prefs.has("balanceHidden")) {
                AppPreferences(context).balanceHidden = prefs.optBoolean("balanceHidden")
            }
            if (prefs.has("foodBudgetPaise")) {
                AppPreferences(context).foodBudgetPaise = prefs.optLong("foodBudgetPaise")
            }
            if (prefs.has("proteinTargetGrams")) {
                AppPreferences(context).proteinTargetGrams = prefs.optInt("proteinTargetGrams")
            }
            if (prefs.has("arenaF1SoundEnabled")) {
                AppPreferences(context).arenaF1SoundEnabled = prefs.optBoolean("arenaF1SoundEnabled", true)
            }
        }

        Summary(
            transactions = transactions.size,
            investments = investments.size,
            tasks = taskRows.size,
            habits = habits.size,
            notes = notes.size,
            exercises = exercises.size,
            meals = meals.size,
            gymSessions = gymSessions.size
        )
    }

    private fun <T> List<T>.toJsonArray(transform: (T) -> JSONObject): JSONArray =
        JSONArray().also { array -> forEach { array.put(transform(it)) } }

    private fun <T> JSONObject.objects(key: String, transform: (JSONObject) -> T): List<T> =
        optJSONArray(key)?.let { array ->
            (0 until array.length()).map { index ->
                transform(array.optJSONObject(index) ?: error("Backup contains an invalid $key entry."))
            }
        } ?: emptyList()

    private fun JSONObject.nullableString(key: String): String? =
        if (!has(key) || isNull(key)) null else optString(key)

    private fun JSONObject.nullableLong(key: String): Long? =
        if (!has(key) || isNull(key)) null else optLong(key)

    private fun JSONObject.nullableInt(key: String): Int? =
        if (!has(key) || isNull(key)) null else optInt(key)

    private fun JSONObject.nullableDouble(key: String): Double? =
        if (!has(key) || isNull(key)) null else optDouble(key)

    private fun JSONObject.requiredId(): String =
        optString("id").takeIf { it.isNotBlank() } ?: error("Backup contains a row without an id.")

    private fun JSONObject.requiredString(key: String): String =
        optString(key).takeIf { it.isNotBlank() } ?: error("Backup contains a row without $key.")

    private fun JSONObject.toNullable(key: String, value: Any?): JSONObject = apply {
        put(key, value ?: JSONObject.NULL)
    }

    private fun MoneyTransactionEntity.toJson() = JSONObject()
        .put("id", id)
        .put("title", title)
        .put("amountPaise", amountPaise)
        .put("category", category)
        .put("isIncome", isIncome)
        .put("occurredAtMillis", occurredAtMillis)
        .put("note", note)

    private fun JSONObject.toTransaction() = MoneyTransactionEntity(
        id = requiredId(),
        title = optString("title"),
        amountPaise = optLong("amountPaise"),
        category = optString("category"),
        isIncome = optBoolean("isIncome"),
        occurredAtMillis = optLong("occurredAtMillis"),
        note = optString("note")
    )

    private fun InvestmentContributionEntity.toJson() = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("category", category)
        .put("amountPaise", amountPaise)
        .put("investedAtMillis", investedAtMillis)
        .put("note", note)

    private fun JSONObject.toInvestment() = InvestmentContributionEntity(
        id = requiredId(),
        name = optString("name"),
        category = optString("category"),
        amountPaise = optLong("amountPaise"),
        investedAtMillis = optLong("investedAtMillis"),
        note = optString("note")
    )

    private fun MonthlyBudgetEntity.toJson() = JSONObject()
        .put("monthKey", monthKey)
        .put("categoryKey", categoryKey)
        .put("limitPaise", limitPaise)

    private fun JSONObject.toBudget() = MonthlyBudgetEntity(
        monthKey = requiredString("monthKey"),
        categoryKey = requiredString("categoryKey"),
        limitPaise = optLong("limitPaise")
    )

    private fun TaskEntity.toJson() = JSONObject()
        .put("id", id)
        .put("title", title)
        .put("description", description)
        .put("priority", priority)
        .put("scheduledDate", scheduledDate)
        .toNullable("scheduledMinute", scheduledMinute)
        .put("reminderEnabled", reminderEnabled)
        .put("isCompleted", isCompleted)
        .toNullable("completedAtMillis", completedAtMillis)
        .put("repeatKind", repeatKind)
        .put("repeatInterval", repeatInterval)
        .put("repeatDays", repeatDays)
        .toNullable("repeatUntil", repeatUntil)
        .toNullable("seriesId", seriesId)

    private fun JSONObject.toTask() = TaskEntity(
        id = requiredId(),
        title = optString("title"),
        description = optString("description"),
        priority = optString("priority").ifBlank { "MEDIUM" },
        scheduledDate = requiredString("scheduledDate"),
        scheduledMinute = nullableInt("scheduledMinute"),
        reminderEnabled = optBoolean("reminderEnabled"),
        isCompleted = optBoolean("isCompleted"),
        completedAtMillis = nullableLong("completedAtMillis"),
        repeatKind = optString("repeatKind").ifBlank { "NONE" },
        repeatInterval = optInt("repeatInterval", 1).coerceAtLeast(1),
        repeatDays = optInt("repeatDays", 0),
        repeatUntil = nullableString("repeatUntil"),
        seriesId = nullableString("seriesId")
    )

    private fun HabitEntity.toJson() = JSONObject()
        .put("id", id)
        .put("title", title)
        .put("createdAtMillis", createdAtMillis)

    private fun JSONObject.toHabit() = HabitEntity(
        id = requiredId(),
        title = optString("title"),
        createdAtMillis = optLong("createdAtMillis")
    )

    private fun HabitCheckInEntity.toJson() = JSONObject()
        .put("habitId", habitId)
        .put("date", date)
        .put("isComplete", isComplete)
        .toNullable("completedAtMillis", completedAtMillis)

    private fun JSONObject.toCheckIn() = HabitCheckInEntity(
        habitId = requiredString("habitId"),
        date = requiredString("date"),
        isComplete = optBoolean("isComplete"),
        completedAtMillis = nullableLong("completedAtMillis")
    )

    private fun TaskNoteEntity.toJson() = JSONObject()
        .put("id", id)
        .put("title", title)
        .put("body", body)
        .put("createdAtMillis", createdAtMillis)

    private fun JSONObject.toNote() = TaskNoteEntity(
        id = requiredId(),
        title = optString("title"),
        body = optString("body"),
        createdAtMillis = optLong("createdAtMillis")
    )

    private fun LifeRecordEntity.toJson() = JSONObject()
        .put("id", id)
        .put("spaceKey", spaceKey)
        .put("recordType", recordType)
        .put("title", title)
        .put("detail", detail)
        .toNullable("metricOne", metricOne)
        .toNullable("metricTwo", metricTwo)
        .put("createdAtMillis", createdAtMillis)

    private fun JSONObject.toLifeRecord() = LifeRecordEntity(
        id = requiredId(),
        spaceKey = requiredString("spaceKey"),
        recordType = optString("recordType"),
        title = optString("title"),
        detail = optString("detail"),
        metricOne = nullableLong("metricOne"),
        metricTwo = nullableDouble("metricTwo"),
        createdAtMillis = optLong("createdAtMillis")
    )

    private fun GymSessionEntity.toJson() = JSONObject()
        .put("date", date)
        .put("dayIndex", dayIndex)
        .put("completedAtMillis", completedAtMillis)

    private fun JSONObject.toGymSession(): GymSessionEntity {
        val day = requiredString("date")
        // Validate the date before writing so a bad backup cannot poison weekly stats.
        runCatching { LocalDate.parse(day) }.getOrElse { error("Backup contains an invalid gym session date.") }
        return GymSessionEntity(
            date = day,
            dayIndex = optInt("dayIndex", 1).coerceIn(1, 7),
            completedAtMillis = optLong("completedAtMillis")
        )
    }

    private fun WorkoutExerciseEntity.toJson() = JSONObject()
        .put("id", id)
        .put("dayIndex", dayIndex)
        .put("name", name)
        .put("sets", sets)
        .put("reps", reps)
        .put("tempo", tempo)
        .put("sortOrder", sortOrder)
        .toNullable("completedWeek", completedWeek)

    private fun JSONObject.toExercise() = WorkoutExerciseEntity(
        id = requiredId(),
        dayIndex = optInt("dayIndex", 1).coerceIn(1, 7),
        name = optString("name"),
        sets = optString("sets"),
        reps = optString("reps"),
        tempo = optString("tempo"),
        sortOrder = optInt("sortOrder"),
        completedWeek = nullableString("completedWeek")
    )

    private fun DietMealEntity.toJson() = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("items", items)
        .put("proteinGrams", proteinGrams)
        .put("costPaise", costPaise)
        .put("sortOrder", sortOrder)
        .toNullable("completedDate", completedDate)

    private fun JSONObject.toMeal() = DietMealEntity(
        id = requiredId(),
        name = optString("name"),
        items = optString("items"),
        proteinGrams = optInt("proteinGrams"),
        costPaise = optLong("costPaise"),
        sortOrder = optInt("sortOrder"),
        completedDate = nullableString("completedDate")
    )
}
