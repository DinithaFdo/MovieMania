package com.moviemania.app

import android.app.Application
import androidx.room.Room
import com.moviemania.app.data.local.MovieManiaDatabase
import com.moviemania.app.data.preferences.UserPreferences
import com.moviemania.app.data.preferences.VidsrcConfigPreferences
import com.moviemania.app.data.repository.MovieRepository
import com.moviemania.app.data.repository.VidsrcConfigRepository
import com.moviemania.app.data.remote.ApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class MovieManiaApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    
    lateinit var database: MovieManiaDatabase
        private set
    
    lateinit var repository: MovieRepository
        private set
    
    lateinit var userPreferences: UserPreferences
        private set

    lateinit var vidsrcConfigRepository: VidsrcConfigRepository
        private set
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize database
        database = Room.databaseBuilder(
            applicationContext,
            MovieManiaDatabase::class.java,
            "moviemania_database"
        ).build()
        
        // Initialize preferences
        userPreferences = UserPreferences(applicationContext)

        // Initialize streaming config cache and refresh it in the background.
        vidsrcConfigRepository = VidsrcConfigRepository(
            preferences = VidsrcConfigPreferences(applicationContext),
            applicationScope = applicationScope
        )
        
        // Initialize repository
        repository = MovieRepository(
            tmdbApi = ApiClient.tmdbApi,
            favoriteDao = database.favoriteDao(),
            continueWatchingDao = database.continueWatchingDao(),
            searchHistoryDao = database.searchHistoryDao()
        )
    }
}
