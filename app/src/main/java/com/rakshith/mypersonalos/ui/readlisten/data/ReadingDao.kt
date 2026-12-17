package com.rakshith.mypersonalos.ui.readlisten.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingDao {
    @Query("SELECT * FROM reading_sources ORDER BY sortOrder ASC, title COLLATE NOCASE ASC")
    fun observeSources(): Flow<List<ReadingSourceEntity>>

    @Query("SELECT * FROM reading_sources ORDER BY sortOrder ASC, title COLLATE NOCASE ASC")
    suspend fun getAllSources(): List<ReadingSourceEntity>

    @Query("SELECT * FROM reading_sources WHERE isEnabled = 1 ORDER BY sortOrder ASC")
    suspend fun getEnabledSources(): List<ReadingSourceEntity>

    @Query("SELECT COUNT(*) FROM reading_sources")
    suspend fun sourceCount(): Int

    @Query("SELECT MAX(lastFetchedAtMillis) FROM reading_sources")
    suspend fun lastFetchedAtMillis(): Long?

    @Upsert
    suspend fun saveSource(source: ReadingSourceEntity)

    @Upsert
    suspend fun saveSources(sources: List<ReadingSourceEntity>)

    @Query("DELETE FROM reading_sources WHERE id = :id")
    suspend fun deleteSource(id: String)

    @Query("DELETE FROM reading_items WHERE sourceId = :sourceId")
    suspend fun deleteItemsForSource(sourceId: String)

    @Query("UPDATE reading_sources SET isEnabled = :enabled WHERE id = :id")
    suspend fun setSourceEnabled(id: String, enabled: Boolean)

    @Query("SELECT * FROM reading_items ORDER BY publishedAtMillis DESC")
    fun observeItems(): Flow<List<ReadingItemEntity>>

    @Query("SELECT * FROM reading_items WHERE isHidden = 0 ORDER BY publishedAtMillis DESC LIMIT :limit")
    suspend fun getRecentItems(limit: Int): List<ReadingItemEntity>

    @Query("SELECT * FROM reading_items WHERE id = :id LIMIT 1")
    suspend fun getItem(id: String): ReadingItemEntity?

    @Query("SELECT * FROM reading_items WHERE id IN (:ids)")
    suspend fun getItemsByIds(ids: List<String>): List<ReadingItemEntity>

    @Upsert
    suspend fun saveItems(items: List<ReadingItemEntity>)

    @Query("UPDATE reading_items SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: String)

    @Query("UPDATE reading_items SET isSaved = :saved WHERE id = :id")
    suspend fun setSaved(id: String, saved: Boolean)

    @Query("UPDATE reading_items SET isHidden = 1 WHERE id = :id")
    suspend fun hide(id: String)

    @Query("UPDATE reading_items SET listenedMillis = :positionMillis WHERE id = :id")
    suspend fun setListenedPosition(id: String, positionMillis: Long)

    @Query("DELETE FROM reading_items WHERE isSaved = 0 AND publishedAtMillis < :cutoffMillis")
    suspend fun pruneOlderThan(cutoffMillis: Long)

    @Query("DELETE FROM reading_items WHERE sourceId = :sourceId AND isSaved = 0 AND publishedAtMillis < :cutoffMillis")
    suspend fun pruneSourceOlderThan(sourceId: String, cutoffMillis: Long)

    @Query("DELETE FROM reading_items")
    suspend fun deleteAllItems()
}
