package com.moviemania.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.moviemania.app.ui.screens.*
import com.moviemania.app.ui.theme.MovieManiaTheme
import com.moviemania.app.ui.viewmodel.DetailViewModel
import com.moviemania.app.ui.viewmodel.HomeViewModel
import com.moviemania.app.ui.viewmodel.SearchViewModel

class MainActivity : ComponentActivity() {
    
    private lateinit var app: MovieManiaApplication
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        app = application as MovieManiaApplication
        
        setContent {
            MovieManiaTheme {
                MovieManiaApp(app)
            }
        }
    }
}

@Composable
fun MovieManiaApp(app: MovieManiaApplication) {
    val navController = rememberNavController()
    
    val homeViewModel = HomeViewModel(app.repository)
    val detailViewModel = DetailViewModel(app.repository)
    val searchViewModel = SearchViewModel(app.repository)
    
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        // Home Screen
        composable("home") {
            HomeScreen(
                viewModel = homeViewModel,
                navController = navController
            )
        }
        
        // Detail Screen
        composable(
            route = "detail/{mediaType}/{mediaId}",
            arguments = listOf(
                navArgument("mediaType") { type = NavType.StringType },
                navArgument("mediaId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val mediaType = backStackEntry.arguments?.getString("mediaType") ?: return@composable
            val mediaId = backStackEntry.arguments?.getInt("mediaId") ?: return@composable
            
            DetailScreen(
                mediaType = mediaType,
                mediaId = mediaId,
                viewModel = detailViewModel,
                navController = navController
            )
        }
        
        // Movie Player Screen
        composable(
            route = "player/movie/{tmdbId}",
            arguments = listOf(
                navArgument("tmdbId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val tmdbId = backStackEntry.arguments?.getString("tmdbId") ?: return@composable
            
            MoviePlayerScreen(
                tmdbId = tmdbId,
                onBackPressed = { navController.popBackStack() }
            )
        }
        
        // TV Player Screen
        composable(
            route = "player/tv/{tmdbId}/{season}/{episode}",
            arguments = listOf(
                navArgument("tmdbId") { type = NavType.StringType },
                navArgument("season") { type = NavType.IntType },
                navArgument("episode") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val tmdbId = backStackEntry.arguments?.getString("tmdbId") ?: return@composable
            val season = backStackEntry.arguments?.getInt("season") ?: return@composable
            val episode = backStackEntry.arguments?.getInt("episode") ?: return@composable
            
            TvPlayerScreen(
                tmdbId = tmdbId,
                season = season,
                episode = episode,
                onBackPressed = { navController.popBackStack() }
            )
        }
        
        // Search Screen
        composable("search") {
            SearchScreen(
                viewModel = searchViewModel,
                navController = navController
            )
        }
        
        // Settings Screen
        composable("settings") {
            SettingsScreen(
                userPreferences = app.userPreferences,
                navController = navController
            )
        }
        
        // Favorites Screen
        composable("favorites") {
            FavoritesScreen(
                repository = app.repository,
                navController = navController
            )
        }
    }
}
