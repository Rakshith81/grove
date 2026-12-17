package com.rakshith.mypersonalos.ui.readlisten.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * The reading cache is deliberately separate from the finance/task databases.
 * Clearing or pruning news can never touch a personal record.
 */
@Database(
    entities = [ReadingSourceEntity::class, ReadingItemEntity::class],
    version = 1,
    exportSchema = true
)
abstract class ReadingDatabase : RoomDatabase() {
    abstract fun readingDao(): ReadingDao

    companion object {
        @Volatile private var instance: ReadingDatabase? = null

        fun get(context: Context): ReadingDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                ReadingDatabase::class.java,
                "grove-reading.db"
            ).build().also { instance = it }
        }
    }
}
