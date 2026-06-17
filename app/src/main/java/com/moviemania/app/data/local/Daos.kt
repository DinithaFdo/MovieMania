package com.moviemania.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
    fun getAllFavorites(): Flow<List<FavoriteEntity>>
    
    @Query("SELECT * FROM favorites WHERE id = :id")
    suspend fun getFavoriteById(id: String): FavoriteEntity?
    
    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE id = :id)")
    fun isFavorite(id: String): Flow<Boolean>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)
    
    @Delete
    suspend fun deleteFavorite(favorite: FavoriteEntity)
    
    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun deleteFavoriteById(id: String)
}

@Dao
interface ContinueWatchingDao {
    @Query("SELECT * FROM continue_watching ORDER BY lastWatchedAt DESC LIMIT 20")
    fun getAllContinueWatching(): Flow<List<ContinueWatchingEntity>>
    
    @Query("SELECT * FROM continue_watching WHERE id = :id")
    suspend fun getContinueWatchingById(id: String): ContinueWatchingEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContinueWatching(item: ContinueWatchingEntity)
    
    @Delete
    suspend fun deleteContinueWatching(item: ContinueWatchingEntity)
    
    @Query("DELETE FROM continue_watching WHERE id = :id")
    suspend fun deleteContinueWatchingById(id: String)
    
    @Query("DELETE FROM continue_watching WHERE lastWatchedAt < :timestamp")
    suspend fun deleteOldItems(timestamp: Long)
}

@Dao
interface SearchHistoryDao {
    @Query("SELECT * FROM search_history ORDER BY timestamp DESC LIMIT 10")
    fun getRecentSearches(): Flow<List<SearchHistoryEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearch(search: SearchHistoryEntity)
    
    @Query("DELETE FROM search_history")
    suspend fun clearAll()
}
