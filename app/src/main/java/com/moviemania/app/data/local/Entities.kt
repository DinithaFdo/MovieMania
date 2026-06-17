package com.moviemania.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String, // Format: "movie_123" or "tv_456"
    val mediaType: String, // "movie", "tv", "anime"
    val tmdbId: Int,
    val title: String,
    val posterPath: String?,
    val voteAverage: Double,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "continue_watching")
data class ContinueWatchingEntity(
    @PrimaryKey val id: String, // Format: "movie_123" or "tv_456_s1_e2"
    val mediaType: String,
    val tmdbId: Int,
    val title: String,
    val posterPath: String?,
    val seasonNumber: Int? = null,
    val episodeNumber: Int? = null,
    val episodeTitle: String? = null,
    val progress: Float = 0f, // 0.0 to 1.0
    val lastWatchedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val query: String,
    val timestamp: Long = System.currentTimeMillis()
)
