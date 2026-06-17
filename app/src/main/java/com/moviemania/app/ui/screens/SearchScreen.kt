package com.moviemania.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.moviemania.app.ui.components.MediaCard
import com.moviemania.app.ui.theme.NetflixBlack
import com.moviemania.app.ui.theme.NetflixMediumGray
import com.moviemania.app.ui.viewmodel.SearchViewModel
import com.moviemania.app.ui.viewmodel.UiState

@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    navController: NavController
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val movieResults by viewModel.movieResults.collectAsState()
    val tvResults by viewModel.tvResults.collectAsState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NetflixBlack)
    ) {
        // Search Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = NetflixMediumGray
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                
                TextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    placeholder = {
                        Text("Search movies, TV shows, anime...")
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color.White
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear",
                                    tint = Color.White
                                )
                            }
                        }
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = NetflixMediumGray,
                        unfocusedContainerColor = NetflixMediumGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = { viewModel.saveSearchQuery(searchQuery) }
                    )
                )
            }
        }
        
        // Results
        if (searchQuery.length >= 2) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(180.dp),
                contentPadding = PaddingValues(48.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Movie Results
                when (movieResults) {
                    is UiState.Success -> {
                        val movies = (movieResults as UiState.Success).data
                        if (movies.isNotEmpty()) {
                            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                                Text(
                                    text = "Movies",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )
                            }
                            items(movies) { movie ->
                                MediaCard(
                                    title = movie.title,
                                    posterPath = movie.posterPath,
                                    rating = movie.voteAverage,
                                    onClick = {
                                        navController.navigate("detail/movie/${movie.id}")
                                    }
                                )
                            }
                        }
                    }
                    else -> {}
                }
                
                // TV Results
                when (tvResults) {
                    is UiState.Success -> {
                        val tvShows = (tvResults as UiState.Success).data
                        if (tvShows.isNotEmpty()) {
                            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                                Text(
                                    text = "TV Shows",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    modifier = Modifier.padding(vertical = 16.dp)
                                )
                            }
                            items(tvShows) { tvShow ->
                                MediaCard(
                                    title = tvShow.name,
                                    posterPath = tvShow.posterPath,
                                    rating = tvShow.voteAverage,
                                    onClick = {
                                        navController.navigate("detail/tv/${tvShow.id}")
                                    }
                                )
                            }
                        }
                    }
                    else -> {}
                }
            }
        } else if (searchQuery.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color.White.copy(alpha = 0.5f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Search for movies, TV shows, or anime",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}
