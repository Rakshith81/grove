package com.rakshith.mypersonalos.ui.readlisten.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** A news or podcast RSS feed the reader follows. */
@Entity(tableName = "reading_sources")
data class ReadingSourceEntity(
    @PrimaryKey val id: String,
    val title: String,
    val url: String,
    /** NEWS or PODCAST. */
    val kind: String,
    /** Comma-separated topic keys, e.g. "world,india". */
    val topics: String,
    val isEnabled: Boolean = true,
    val isBuiltIn: Boolean = false,
    val sortOrder: Int = 0,
    val lastFetchedAtMillis: Long? = null,
    val lastError: String? = null
)

/** One cached headline or podcast episode. Full article text is never stored. */
@Entity(
    tableName = "reading_items",
    indices = [
        Index("sourceId"),
        Index("publishedAtMillis"),
        Index("kind"),
        Index("isSaved"),
        Index("isHidden")
    ]
)
data class ReadingItemEntity(
    @PrimaryKey val id: String,
    val sourceId: String,
    val sourceTitle: String,
    /** NEWS or PODCAST. */
    val kind: String,
    val title: String,
    val link: String,
    val summary: String,
    val imageUrl: String? = null,
    val audioUrl: String? = null,
    val durationSeconds: Int? = null,
    val publishedAtMillis: Long,
    val topics: String,
    val isRead: Boolean = false,
    val isSaved: Boolean = false,
    val isHidden: Boolean = false,
    val listenedMillis: Long = 0L
)
