package com.rakshith.mypersonalos.ui.tasks.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.rakshith.mypersonalos.ui.health.data.DietMealEntity
import com.rakshith.mypersonalos.ui.health.data.HealthDao
import com.rakshith.mypersonalos.ui.health.data.WorkoutExerciseEntity

@Database(
    entities = [
        TaskEntity::class,
        HabitEntity::class,
        HabitCheckInEntity::class,
        TaskNoteEntity::class,
        LifeRecordEntity::class,
        WorkoutExerciseEntity::class,
        DietMealEntity::class,
        GymSessionEntity::class,
        GymSettingsEntity::class
    ],
    version = 7,
    exportSchema = true
)
abstract class TaskDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun healthDao(): HealthDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN reminderEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("CREATE TABLE IF NOT EXISTS life_records (id TEXT NOT NULL PRIMARY KEY, spaceKey TEXT NOT NULL, recordType TEXT NOT NULL, title TEXT NOT NULL, detail TEXT NOT NULL, metricOne INTEGER, metricTwo REAL, createdAtMillis INTEGER NOT NULL)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_life_records_spaceKey ON life_records(spaceKey)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_life_records_createdAtMillis ON life_records(createdAtMillis)")
            }
        }
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS ai_chat_messages (id TEXT NOT NULL PRIMARY KEY, conversationKey TEXT NOT NULL, sender TEXT NOT NULL, text TEXT NOT NULL, createdAtMillis INTEGER NOT NULL)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_ai_chat_messages_conversationKey_createdAtMillis ON ai_chat_messages(conversationKey, createdAtMillis)")
            }
        }
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS workout_exercises (" +
                        "id TEXT NOT NULL PRIMARY KEY, " +
                        "dayIndex INTEGER NOT NULL, " +
                        "name TEXT NOT NULL, " +
                        "sets TEXT NOT NULL, " +
                        "reps TEXT NOT NULL, " +
                        "tempo TEXT NOT NULL, " +
                        "sortOrder INTEGER NOT NULL, " +
                        "completedWeek TEXT)"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_workout_exercises_dayIndex ON workout_exercises(dayIndex)")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS diet_meals (" +
                        "id TEXT NOT NULL PRIMARY KEY, " +
                        "name TEXT NOT NULL, " +
                        "items TEXT NOT NULL, " +
                        "proteinGrams INTEGER NOT NULL, " +
                        "costPaise INTEGER NOT NULL, " +
                        "sortOrder INTEGER NOT NULL, " +
                        "completedDate TEXT)"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_diet_meals_sortOrder ON diet_meals(sortOrder)")
            }
        }
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN repeatKind TEXT NOT NULL DEFAULT 'NONE'")
                db.execSQL("ALTER TABLE tasks ADD COLUMN repeatInterval INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE tasks ADD COLUMN repeatDays INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE tasks ADD COLUMN repeatUntil TEXT")
                db.execSQL("ALTER TABLE tasks ADD COLUMN seriesId TEXT")
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_tasks_seriesId_scheduledDate " +
                        "ON tasks(seriesId, scheduledDate)"
                )
            }
        }
        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS ai_chat_messages")
            }
        }
        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS gym_sessions (" +
                        "date TEXT NOT NULL PRIMARY KEY, " +
                        "dayIndex INTEGER NOT NULL, " +
                        "completedAtMillis INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS gym_settings (" +
                        "id INTEGER NOT NULL PRIMARY KEY, " +
                        "weeklyTarget INTEGER NOT NULL)"
                )
            }
        }
        @Volatile private var instance: TaskDatabase? = null

        fun get(context: Context): TaskDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                TaskDatabase::class.java,
                "mypersonalos-tasks.db"
            ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7).build().also { instance = it }
        }
    }
}
