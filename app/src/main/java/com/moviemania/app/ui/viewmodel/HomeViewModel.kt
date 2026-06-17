package com.moviemania.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moviemania.app.data.local.ContinueWatchingEntity
import com.moviemania.app.data.local.FavoriteEntity
import com.moviemania.app.data.model.Genre
import com.moviemania.app.data.model.Movie
import com.moviemania.app.data.model.TvShow
import com.moviemania.app.data.repository.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

class HomeViewModel(private val repository: MovieRepository) : ViewModel() {
    
    private val _trendingMovies = MutableStateFlow<UiState<List<Movie>>>(UiState.Loading)
    val trendingMovies: StateFlow<UiState<List<Movie>>> = _trendingMovies.asStateFlow()
    
    private val _popularMovies = MutableStateFlow<UiState<List<Movie>>>(UiState.Loading)
    val popularMovies: StateFlow<UiState<List<Movie>>> = _popularMovies.asStateFlow()
    
    private val _topRatedMovies = MutableStateFlow<UiState<List<Movie>>>(UiState.Loading)
    val topRatedMovies: StateFlow<UiState<List<Movie>>> = _topRatedMovies.asStateFlow()
    
    private val _trendingTvShows = MutableStateFlow<UiState<List<TvShow>>>(UiState.Loading)
    val trendingTvShows: StateFlow<UiState<List<TvShow>>> = _trendingTvShows.asStateFlow()
    
    private val _popularTvShows = MutableStateFlow<UiState<List<TvShow>>>(UiState.Loading)
    val popularTvShows: StateFlow<UiState<List<TvShow>>> = _popularTvShows.asStateFlow()
    
    private val _anime = MutableStateFlow<UiState<List<TvShow>>>(UiState.Loading)
    val anime: StateFlow<UiState<List<TvShow>>> = _anime.asStateFlow()
    
    private val _continueWatching = MutableStateFlow<List<ContinueWatchingEntity>>(emptyList())
    val continueWatching: StateFlow<List<ContinueWatchingEntity>> = _continueWatching.asStateFlow()
    
    private val _movieGenres = MutableStateFlow<List<Genre>>(emptyList())
    val movieGenres: StateFlow<List<Genre>> = _movieGenres.asStateFlow()
    
    private val _tvGenres = MutableStateFlow<List<Genre>>(emptyList())
    val tvGenres: StateFlow<List<Genre>> = _tvGenres.asStateFlow()
    
    init {
        loadHomeContent()
    }
    
    fun loadHomeContent() {
        loadTrendingMovies()
        loadPopularMovies()
        loadTopRatedMovies()
        loadTrendingTvShows()
        loadPopularTvShows()
        loadAnime()
        loadContinueWatching()
        loadGenres()
    }
    
    private fun loadTrendingMovies() {
        viewModelScope.launch {
            _trendingMovies.value = UiState.Loading
            repository.getTrendingMovies()
                .onSuccess { _trendingMovies.value = UiState.Success(it) }
                .onFailure { _trendingMovies.value = UiState.Error(it.message ?: "Unknown error") }
        }
    }
    
    private fun loadPopularMovies() {
        viewModelScope.launch {
            _popularMovies.value = UiState.Loading
            repository.getPopularMovies()
                .onSuccess { _popularMovies.value = UiState.Success(it) }
                .onFailure { _popularMovies.value = UiState.Error(it.message ?: "Unknown error") }
        }
    }
    
    private fun loadTopRatedMovies() {
        viewModelScope.launch {
            _topRatedMovies.value = UiState.Loading
            repository.getTopRatedMovies()
                .onSuccess { _topRatedMovies.value = UiState.Success(it) }
                .onFailure { _topRatedMovies.value = UiState.Error(it.message ?: "Unknown error") }
        }
    }
    
    private fun loadTrendingTvShows() {
        viewModelScope.launch {
            _trendingTvShows.value = UiState.Loading
            repository.getTrendingTvShows()
                .onSuccess { _trendingTvShows.value = UiState.Success(it) }
                .onFailure { _trendingTvShows.value = UiState.Error(it.message ?: "Unknown error") }
        }
    }
    
    private fun loadPopularTvShows() {
        viewModelScope.launch {
            _popularTvShows.value = UiState.Loading
            repository.getPopularTvShows()
                .onSuccess { _popularTvShows.value = UiState.Success(it) }
                .onFailure { _popularTvShows.value = UiState.Error(it.message ?: "Unknown error") }
        }
    }
    
    private fun loadAnime() {
        viewModelScope.launch {
            _anime.value = UiState.Loading
            repository.getAnime()
                .onSuccess { _anime.value = UiState.Success(it) }
                .onFailure { _anime.value = UiState.Error(it.message ?: "Unknown error") }
        }
    }
    
    private fun loadContinueWatching() {
        viewModelScope.launch {
            repository.getAllContinueWatching().collect {
                _continueWatching.value = it
            }
        }
    }
    
    private fun loadGenres() {
        viewModelScope.launch {
            repository.getMovieGenres()
                .onSuccess { _movieGenres.value = it }
            repository.getTvGenres()
                .onSuccess { _tvGenres.value = it }
        }
    }
    
    fun loadMoviesByGenre(genreId: Int) {
        viewModelScope.launch {
            _popularMovies.value = UiState.Loading
            repository.discoverMovies(genres = genreId.toString())
                .onSuccess { _popularMovies.value = UiState.Success(it) }
                .onFailure { _popularMovies.value = UiState.Error(it.message ?: "Unknown error") }
        }
    }
    
    fun loadTvShowsByGenre(genreId: Int) {
        viewModelScope.launch {
            _popularTvShows.value = UiState.Loading
            repository.discoverTvShows(genres = genreId.toString())
                .onSuccess { _popularTvShows.value = UiState.Success(it) }
                .onFailure { _popularTvShows.value = UiState.Error(it.message ?: "Unknown error") }
        }
    }
}
