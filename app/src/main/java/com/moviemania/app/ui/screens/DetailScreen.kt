package com.moviemania.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.moviemania.app.data.model.MediaType
import com.moviemania.app.ui.components.FocusableButton
import com.moviemania.app.ui.components.RatingBar
import com.moviemania.app.ui.theme.NetflixBlack
import com.moviemania.app.ui.theme.NetflixRed
import com.moviemania.app.ui.viewmodel.DetailViewModel
import com.moviemania.app.ui.viewmodel.UiState
import com.moviemania.app.util.Constants

@Composable
fun DetailScreen(
    mediaType: String,
    mediaId: Int,
    viewModel: DetailViewModel,
    navController: NavController
) {
    LaunchedEffect(mediaId) {
        when (mediaType) {
            MediaType.MOVIE -> viewModel.loadMovieDetails(mediaId)
            MediaType.TV -> viewModel.loadTvShowDetails(mediaId)
        }
    }
    
    val isFavorite by viewModel.isFavorite.collectAsState()
    val cast by viewModel.cast.collectAsState()
    val episodes by viewModel.episodes.collectAsState()
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NetflixBlack)
    ) {
        when (mediaType) {
            MediaType.MOVIE -> {
                val movieDetails by viewModel.movieDetails.collectAsState()
                when (movieDetails) {
                    is UiState.Success -> {
                        val movie = (movieDetails as UiState.Success).data
                        MovieDetailContent(
                            movie = movie,
                            cast = cast,
                            isFavorite = isFavorite,
                            onPlayClick = {
                                navController.navigate("player/movie/${movie.id}")
                            },
                            onFavoriteClick = {
                                viewModel.toggleFavorite(
                                    "${MediaType.MOVIE}_${movie.id}",
                                    MediaType.MOVIE,
                                    movie.id,
                                    movie.title,
                                    movie.posterPath,
                                    movie.voteAverage
                                )
                            },
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                    is UiState.Loading -> LoadingScreen()
                    is UiState.Error -> ErrorScreen((movieDetails as UiState.Error).message)
                }
            }
            MediaType.TV -> {
                val tvDetails by viewModel.tvShowDetails.collectAsState()
                val selectedSeason by viewModel.selectedSeason.collectAsState()
                when (tvDetails) {
                    is UiState.Success -> {
                        val tvShow = (tvDetails as UiState.Success).data
                        TvDetailContent(
                            tvShow = tvShow,
                            cast = cast,
                            episodes = episodes,
                            selectedSeason = selectedSeason,
                            isFavorite = isFavorite,
                            onSeasonSelected = { seasonNumber ->
                                viewModel.loadSeasonEpisodes(tvShow.id, seasonNumber)
                            },
                            onEpisodeClick = { season, episode ->
                                // Use TMDB ID directly - vidsrc supports it
                                navController.navigate("player/tv/${tvShow.id}/$season/$episode")
                            },
                            onFavoriteClick = {
                                viewModel.toggleFavorite(
                                    "${MediaType.TV}_${tvShow.id}",
                                    MediaType.TV,
                                    tvShow.id,
                                    tvShow.name,
                                    tvShow.posterPath,
                                    tvShow.voteAverage
                                )
                            },
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                    is UiState.Loading -> LoadingScreen()
                    is UiState.Error -> ErrorScreen((tvDetails as UiState.Error).message)
                }
            }
        }
    }
}

@Composable
fun MovieDetailContent(
    movie: com.moviemania.app.data.model.tmdb.TmdbMovieDetails,
    cast: List<com.moviemania.app.data.model.Cast>,
    isFavorite: Boolean,
    onPlayClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onBackClick: () -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        // Hero Section
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(500.dp)
            ) {
                AsyncImage(
                    model = Constants.getBackdropUrl(movie.backdropPath),
                    contentDescription = movie.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    NetflixBlack
                                )
                            )
                        )
                )
                
                // Back button
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                
                // Movie Info
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(48.dp)
                        .fillMaxWidth(0.6f)
                ) {
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RatingBar(rating = movie.voteAverage)
                        movie.releaseDate?.let {
                            Text(
                                text = it.take(4),
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                        movie.runtime?.let {
                            Text(
                                text = "${it}min",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    movie.tagline?.let {
                        if (it.isNotBlank()) {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                    }
                    
                    movie.genres?.let { genres ->
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(genres) { genre ->
                                Surface(
                                    color = Color.White.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = genre.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    val context = LocalContext.current
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        FocusableButton(
                            text = "Play",
                            onClick = onPlayClick
                        )
                        
                        var favButtonFocused by remember { mutableStateOf(false) }
                        Surface(
                            onClick = {
                                onFavoriteClick()
                                android.widget.Toast.makeText(
                                    context,
                                    if (!isFavorite) "Added to favorites" else "Removed from favorites",
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = when {
                                favButtonFocused -> NetflixRed.copy(alpha = 0.3f)
                                else -> Color.White.copy(alpha = 0.15f)
                            },
                            modifier = Modifier
                                .size(56.dp)
                                .scale(if (favButtonFocused) 1.1f else 1f)
                                .border(
                                    width = if (favButtonFocused) 3.dp else 0.dp,
                                    color = if (favButtonFocused) NetflixRed else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .onFocusChanged { favButtonFocused = it.isFocused }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (isFavorite) NetflixRed else Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        
        // Overview
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(48.dp)
            ) {
                Text(
                    text = "Overview",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = movie.overview,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
        
        // Cast
        if (cast.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 48.dp)
                ) {
                    Text(
                        text = "Cast",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        items(cast) { actor ->
                            CastCard(actor)
                        }
                    }
                }
            }
        }
        
        item { Spacer(modifier = Modifier.height(48.dp)) }
    }
}

@Composable
fun TvDetailContent(
    tvShow: com.moviemania.app.data.model.tmdb.TmdbTvDetails,
    cast: List<com.moviemania.app.data.model.Cast>,
    episodes: List<com.moviemania.app.data.model.Episode>,
    selectedSeason: com.moviemania.app.data.model.Season?,
    isFavorite: Boolean,
    onSeasonSelected: (Int) -> Unit,
    onEpisodeClick: (Int, Int) -> Unit,
    onFavoriteClick: () -> Unit,
    onBackClick: () -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        // Hero Section (similar to movie)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(500.dp)
            ) {
                AsyncImage(
                    model = Constants.getBackdropUrl(tvShow.backdropPath),
                    contentDescription = tvShow.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    NetflixBlack
                                )
                            )
                        )
                )
                
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(48.dp)
                        .fillMaxWidth(0.6f)
                ) {
                    Text(
                        text = tvShow.name,
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RatingBar(rating = tvShow.voteAverage)
                        tvShow.firstAirDate?.let {
                            Text(
                                text = it.take(4),
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                        tvShow.numberOfSeasons?.let {
                            Text(
                                text = "$it Seasons",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    tvShow.genres?.let { genres ->
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(genres) { genre ->
                                Surface(
                                    color = Color.White.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = genre.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        if (episodes.isNotEmpty()) {
                            FocusableButton(
                                text = "Play S${selectedSeason?.seasonNumber}E1",
                                onClick = {
                                    selectedSeason?.let {
                                        onEpisodeClick(it.seasonNumber, 1)
                                    }
                                }
                            )
                        }
                        
                        IconButton(onClick = onFavoriteClick) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isFavorite) Color.Red else Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }
        }
        
        // Overview
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(48.dp)
            ) {
                Text(
                    text = "Overview",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = tvShow.overview,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
        
        // Season Selector
        item {
            tvShow.seasons?.let { seasons ->
                Column(modifier = Modifier.padding(horizontal = 48.dp)) {
                    Text(
                        text = "Seasons",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(seasons.filter { it.seasonNumber > 0 }) { season ->
                            var isFocused by remember { mutableStateOf(false) }
                            val isSelected = season.seasonNumber == selectedSeason?.seasonNumber
                            
                            Surface(
                                onClick = { onSeasonSelected(season.seasonNumber) },
                                color = when {
                                    isSelected -> NetflixRed
                                    isFocused -> NetflixRed.copy(alpha = 0.3f)
                                    else -> Color.White.copy(alpha = 0.15f)
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .scale(if (isFocused) 1.05f else 1f)
                                    .border(
                                        width = if (isFocused) 2.dp else 0.dp,
                                        color = if (isFocused) NetflixRed else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .onFocusChanged { isFocused = it.isFocused },
                                tonalElevation = if (isFocused) 8.dp else 2.dp
                            ) {
                                Text(
                                    text = "Season ${season.seasonNumber}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        
        // Episodes Grid
        if (episodes.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(48.dp)
                ) {
                    Text(
                        text = "Episodes",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    episodes.forEach { episode ->
                        EpisodeCard(
                            episode = episode,
                            onClick = {
                                onEpisodeClick(episode.seasonNumber, episode.episodeNumber)
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
        
        // Cast
        if (cast.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 48.dp)
                ) {
                    Text(
                        text = "Cast",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        items(cast) { actor ->
                            CastCard(actor)
                        }
                    }
                }
            }
        }
        
        item { Spacer(modifier = Modifier.height(48.dp)) }
    }
}

@Composable
fun EpisodeCard(
    episode: com.moviemania.app.data.model.Episode,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    
    Surface(
        onClick = onClick,
        color = if (isFocused) NetflixRed.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.1f),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .scale(if (isFocused) 1.03f else 1f)
            .border(
                width = if (isFocused) 4.dp else 0.dp,
                color = if (isFocused) NetflixRed else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .onFocusChanged { isFocused = it.isFocused },
        tonalElevation = if (isFocused) 12.dp else 2.dp
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            AsyncImage(
                model = Constants.getBackdropUrl(episode.stillPath),
                contentDescription = episode.name,
                modifier = Modifier
                    .width(200.dp)
                    .height(96.dp)
                    .clip(RoundedCornerShape(4.dp)),
                contentScale = ContentScale.Crop
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${episode.episodeNumber}. ${episode.name}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = episode.overview,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.7f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun CastCard(actor: com.moviemania.app.data.model.Cast) {
    Column(
        modifier = Modifier.width(120.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = Constants.getProfileUrl(actor.profilePath),
            contentDescription = actor.name,
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = actor.name,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = actor.character,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.7f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = Color.Red)
    }
}

@Composable
fun ErrorScreen(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Error: $message",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Red
        )
    }
}
