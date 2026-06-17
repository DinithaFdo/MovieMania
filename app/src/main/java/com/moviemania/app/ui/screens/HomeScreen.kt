package com.moviemania.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.moviemania.app.data.model.Movie
import com.moviemania.app.data.model.TvShow
import com.moviemania.app.ui.components.HeroCard
import com.moviemania.app.ui.components.MediaCard
import com.moviemania.app.ui.components.MediaRow
import com.moviemania.app.ui.theme.NetflixBlack
import com.moviemania.app.ui.viewmodel.HomeViewModel
import com.moviemania.app.ui.viewmodel.UiState

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    navController: NavController
) {
    var selectedTab by remember { mutableStateOf(0) }
    
    val trendingMovies by viewModel.trendingMovies.collectAsState()
    val popularMovies by viewModel.popularMovies.collectAsState()
    val topRatedMovies by viewModel.topRatedMovies.collectAsState()
    val trendingTvShows by viewModel.trendingTvShows.collectAsState()
    val popularTvShows by viewModel.popularTvShows.collectAsState()
    val anime by viewModel.anime.collectAsState()
    val continueWatching by viewModel.continueWatching.collectAsState()
    
    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(NetflixBlack)
    ) {
        // Sidebar Navigation
        NavigationSidebar(
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it },
            onSearchClick = { navController.navigate("search") },
            onSettingsClick = { navController.navigate("settings") },
            onFavoritesClick = { navController.navigate("favorites") }
        )
        
        // Main Content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            when (selectedTab) {
                0 -> HomeContent(
                    trendingMovies = trendingMovies,
                    popularMovies = popularMovies,
                    topRatedMovies = topRatedMovies,
                    trendingTvShows = trendingTvShows,
                    popularTvShows = popularTvShows,
                    continueWatching = continueWatching,
                    onMovieClick = { movieId ->
                        navController.navigate("detail/movie/$movieId")
                    },
                    onTvShowClick = { tvId ->
                        navController.navigate("detail/tv/$tvId")
                    }
                )
                1 -> MoviesContent(
                    popularMovies = popularMovies,
                    topRatedMovies = topRatedMovies,
                    onMovieClick = { movieId ->
                        navController.navigate("detail/movie/$movieId")
                    }
                )
                2 -> TvShowsContent(
                    trendingTvShows = trendingTvShows,
                    popularTvShows = popularTvShows,
                    onTvShowClick = { tvId ->
                        navController.navigate("detail/tv/$tvId")
                    }
                )
                3 -> AnimeContent(
                    anime = anime,
                    onAnimeClick = { tvId ->
                        navController.navigate("detail/tv/$tvId")
                    }
                )
            }
        }
    }
}

@Composable
fun NavigationSidebar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onFavoritesClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(200.dp)
            .fillMaxHeight()
            .background(Color.Black.copy(alpha = 0.9f))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "MovieMania",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.Red,
            modifier = Modifier.padding(vertical = 24.dp)
        )
        
        NavItem(
            icon = Icons.Default.Home,
            text = "Home",
            isSelected = selectedTab == 0,
            onClick = { onTabSelected(0) }
        )
        
        NavItem(
            icon = Icons.Default.Movie,
            text = "Movies",
            isSelected = selectedTab == 1,
            onClick = { onTabSelected(1) }
        )
        
        NavItem(
            icon = Icons.Default.Tv,
            text = "TV Shows",
            isSelected = selectedTab == 2,
            onClick = { onTabSelected(2) }
        )
        
        NavItem(
            icon = Icons.Default.Tv,
            text = "Anime",
            isSelected = selectedTab == 3,
            onClick = { onTabSelected(3) }
        )
        
        Spacer(modifier = Modifier.weight(1f))
        
        NavItem(
            icon = Icons.Default.Search,
            text = "Search",
            isSelected = false,
            onClick = onSearchClick
        )
        
        NavItem(
            icon = Icons.Default.Favorite,
            text = "Favorites",
            isSelected = false,
            onClick = onFavoritesClick
        )
        
        NavItem(
            icon = Icons.Default.Settings,
            text = "Settings",
            isSelected = false,
            onClick = onSettingsClick
        )
    }
}

@Composable
fun NavItem(
    icon: ImageVector,
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .scale(if (isFocused) 1.05f else 1f)
            .then(
                if (isFocused) Modifier.border(3.dp, Color.White, RoundedCornerShape(8.dp))
                else Modifier
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable(),
        color = when {
            isFocused -> Color.Red.copy(alpha = 0.4f)
            isSelected -> Color.Red.copy(alpha = 0.2f)
            else -> Color.Transparent
        },
        shape = RoundedCornerShape(8.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = if (isSelected || isFocused) Color.Red else Color.White,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isSelected || isFocused) Color.White else Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun HomeContent(
    trendingMovies: UiState<List<Movie>>,
    popularMovies: UiState<List<Movie>>,
    topRatedMovies: UiState<List<Movie>>,
    trendingTvShows: UiState<List<TvShow>>,
    popularTvShows: UiState<List<TvShow>>,
    continueWatching: List<com.moviemania.app.data.local.ContinueWatchingEntity>,
    onMovieClick: (Int) -> Unit,
    onTvShowClick: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        // Hero Section
        item {
            when (trendingMovies) {
                is UiState.Success -> {
                    val heroMovie = trendingMovies.data.firstOrNull()
                    heroMovie?.let {
                        HeroCard(
                            title = it.title,
                            overview = it.overview,
                            backdropPath = it.backdropPath,
                            rating = it.voteAverage,
                            onPlayClick = { onMovieClick(it.id) },
                            onDetailsClick = { onMovieClick(it.id) }
                        )
                    }
                }
                else -> {}
            }
        }
        
        // Continue Watching
        if (continueWatching.isNotEmpty()) {
            item {
                MediaRow(
                    title = "Continue Watching",
                    items = continueWatching,
                    onItemClick = { item ->
                        if (item.mediaType == "movie") {
                            onMovieClick(item.tmdbId)
                        } else {
                            onTvShowClick(item.tmdbId)
                        }
                    },
                    itemContent = { item ->
                        MediaCard(
                            title = item.title,
                            posterPath = item.posterPath,
                            rating = 0.0,
                            onClick = {}
                        )
                    }
                )
            }
        }
        
        // Trending Movies
        item {
            when (trendingMovies) {
                is UiState.Success -> {
                    MediaRow(
                        title = "Trending Movies",
                        items = trendingMovies.data,
                        onItemClick = { onMovieClick(it.id) },
                        itemContent = { movie ->
                            MediaCard(
                                title = movie.title,
                                posterPath = movie.posterPath,
                                rating = movie.voteAverage,
                                onClick = {}
                            )
                        }
                    )
                }
                is UiState.Loading -> LoadingRow()
                is UiState.Error -> ErrorRow(trendingMovies.message)
            }
        }
        
        // Popular Movies
        item {
            when (popularMovies) {
                is UiState.Success -> {
                    MediaRow(
                        title = "Popular Movies",
                        items = popularMovies.data,
                        onItemClick = { onMovieClick(it.id) },
                        itemContent = { movie ->
                            MediaCard(
                                title = movie.title,
                                posterPath = movie.posterPath,
                                rating = movie.voteAverage,
                                onClick = {}
                            )
                        }
                    )
                }
                else -> {}
            }
        }
        
        // Trending TV Shows
        item {
            when (trendingTvShows) {
                is UiState.Success -> {
                    MediaRow(
                        title = "Trending TV Shows",
                        items = trendingTvShows.data,
                        onItemClick = { onTvShowClick(it.id) },
                        itemContent = { tvShow ->
                            MediaCard(
                                title = tvShow.name,
                                posterPath = tvShow.posterPath,
                                rating = tvShow.voteAverage,
                                onClick = {}
                            )
                        }
                    )
                }
                else -> {}
            }
        }
        
        // Popular TV Shows
        item {
            when (popularTvShows) {
                is UiState.Success -> {
                    MediaRow(
                        title = "Popular TV Shows",
                        items = popularTvShows.data,
                        onItemClick = { onTvShowClick(it.id) },
                        itemContent = { tvShow ->
                            MediaCard(
                                title = tvShow.name,
                                posterPath = tvShow.posterPath,
                                rating = tvShow.voteAverage,
                                onClick = {}
                            )
                        }
                    )
                }
                else -> {}
            }
        }
        
        item { Spacer(modifier = Modifier.height(48.dp)) }
    }
}

@Composable
fun MoviesContent(
    popularMovies: UiState<List<Movie>>,
    topRatedMovies: UiState<List<Movie>>,
    onMovieClick: (Int) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            when (popularMovies) {
                is UiState.Success -> {
                    val heroMovie = popularMovies.data.firstOrNull()
                    heroMovie?.let {
                        HeroCard(
                            title = it.title,
                            overview = it.overview,
                            backdropPath = it.backdropPath,
                            rating = it.voteAverage,
                            onPlayClick = { onMovieClick(it.id) },
                            onDetailsClick = { onMovieClick(it.id) }
                        )
                    }
                }
                else -> {}
            }
        }
        
        item {
            when (popularMovies) {
                is UiState.Success -> {
                    MediaRow(
                        title = "Popular Movies",
                        items = popularMovies.data,
                        onItemClick = { onMovieClick(it.id) },
                        itemContent = { movie ->
                            MediaCard(
                                title = movie.title,
                                posterPath = movie.posterPath,
                                rating = movie.voteAverage,
                                onClick = {}
                            )
                        }
                    )
                }
                else -> {}
            }
        }
        
        item {
            when (topRatedMovies) {
                is UiState.Success -> {
                    MediaRow(
                        title = "Top Rated Movies",
                        items = topRatedMovies.data,
                        onItemClick = { onMovieClick(it.id) },
                        itemContent = { movie ->
                            MediaCard(
                                title = movie.title,
                                posterPath = movie.posterPath,
                                rating = movie.voteAverage,
                                onClick = {}
                            )
                        }
                    )
                }
                else -> {}
            }
        }
    }
}

@Composable
fun TvShowsContent(
    trendingTvShows: UiState<List<TvShow>>,
    popularTvShows: UiState<List<TvShow>>,
    onTvShowClick: (Int) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            when (trendingTvShows) {
                is UiState.Success -> {
                    val heroShow = trendingTvShows.data.firstOrNull()
                    heroShow?.let {
                        HeroCard(
                            title = it.name,
                            overview = it.overview,
                            backdropPath = it.backdropPath,
                            rating = it.voteAverage,
                            onPlayClick = { onTvShowClick(it.id) },
                            onDetailsClick = { onTvShowClick(it.id) }
                        )
                    }
                }
                else -> {}
            }
        }
        
        item {
            when (trendingTvShows) {
                is UiState.Success -> {
                    MediaRow(
                        title = "Trending TV Shows",
                        items = trendingTvShows.data,
                        onItemClick = { onTvShowClick(it.id) },
                        itemContent = { tvShow ->
                            MediaCard(
                                title = tvShow.name,
                                posterPath = tvShow.posterPath,
                                rating = tvShow.voteAverage,
                                onClick = {}
                            )
                        }
                    )
                }
                else -> {}
            }
        }
        
        item {
            when (popularTvShows) {
                is UiState.Success -> {
                    MediaRow(
                        title = "Popular TV Shows",
                        items = popularTvShows.data,
                        onItemClick = { onTvShowClick(it.id) },
                        itemContent = { tvShow ->
                            MediaCard(
                                title = tvShow.name,
                                posterPath = tvShow.posterPath,
                                rating = tvShow.voteAverage,
                                onClick = {}
                            )
                        }
                    )
                }
                else -> {}
            }
        }
    }
}

@Composable
fun AnimeContent(
    anime: UiState<List<TvShow>>,
    onAnimeClick: (Int) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            when (anime) {
                is UiState.Success -> {
                    val heroAnime = anime.data.firstOrNull()
                    heroAnime?.let {
                        HeroCard(
                            title = it.name,
                            overview = it.overview,
                            backdropPath = it.backdropPath,
                            rating = it.voteAverage,
                            onPlayClick = { onAnimeClick(it.id) },
                            onDetailsClick = { onAnimeClick(it.id) }
                        )
                    }
                }
                else -> {}
            }
        }
        
        item {
            when (anime) {
                is UiState.Success -> {
                    MediaRow(
                        title = "Popular Anime",
                        items = anime.data,
                        onItemClick = { onAnimeClick(it.id) },
                        itemContent = { tvShow ->
                            MediaCard(
                                title = tvShow.name,
                                posterPath = tvShow.posterPath,
                                rating = tvShow.voteAverage,
                                onClick = {}
                            )
                        }
                    )
                }
                is UiState.Loading -> LoadingRow()
                is UiState.Error -> ErrorRow(anime.message)
            }
        }
    }
}

@Composable
fun LoadingRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(270.dp)
            .padding(48.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(color = Color.Red)
    }
}

@Composable
fun ErrorRow(message: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(270.dp)
            .padding(48.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Error: $message",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Red
        )
    }
}
