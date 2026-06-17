package com.moviemania.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moviemania.app.data.local.FavoriteEntity
import com.moviemania.app.data.model.Cast
import com.moviemania.app.data.model.Episode
import com.moviemania.app.data.model.MediaType
import com.moviemania.app.data.model.Season
import com.moviemania.app.data.model.tmdb.TmdbMovieDetails
import com.moviemania.app.data.model.tmdb.TmdbTvDetails
import com.moviemania.app.data.repository.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetailViewModel(private val repository: MovieRepository) : ViewModel() {
    
    private val _movieDetails = MutableStateFlow<UiState<TmdbMovieDetails>>(UiState.Loading)
    val movieDetails: StateFlow<UiState<TmdbMovieDetails>> = _movieDetails.asStateFlow()
    
    private val _tvShowDetails = MutableStateFlow<UiState<TmdbTvDetails>>(UiState.Loading)
    val tvShowDetails: StateFlow<UiState<TmdbTvDetails>> = _tvShowDetails.asStateFlow()
    
    private val _cast = MutableStateFlow<List<Cast>>(emptyList())
    val cast: StateFlow<List<Cast>> = _cast.asStateFlow()
    
    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()
    
    private val _selectedSeason = MutableStateFlow<Season?>(null)
    val selectedSeason: StateFlow<Season?> = _selectedSeason.asStateFlow()
    
    private val _episodes = MutableStateFlow<List<Episode>>(emptyList())
    val episodes: StateFlow<List<Episode>> = _episodes.asStateFlow()
    
    fun loadMovieDetails(movieId: Int) {
        viewModelScope.launch {
            _movieDetails.value = UiState.Loading
            repository.getMovieDetails(movieId)
                .onSuccess { movie ->
                    _movieDetails.value = UiState.Success(movie)
                    loadMovieCast(movieId)
                    checkFavoriteStatus("${MediaType.MOVIE}_$movieId")
                }
                .onFailure { _movieDetails.value = UiState.Error(it.message ?: "Unknown error") }
        }
    }
    
    fun loadTvShowDetails(tvId: Int) {
        viewModelScope.launch {
            _tvShowDetails.value = UiState.Loading
            repository.getTvShowDetails(tvId)
                .onSuccess { tvShow ->
                    _tvShowDetails.value = UiState.Success(tvShow)
                    loadTvShowCast(tvId)
                    checkFavoriteStatus("${MediaType.TV}_$tvId")
                    // Load first season by default
                    tvShow.seasons?.firstOrNull { it.seasonNumber > 0 }?.let {
                        loadSeasonEpisodes(tvId, it.seasonNumber)
                    }
                }
                .onFailure { _tvShowDetails.value = UiState.Error(it.message ?: "Unknown error") }
        }
    }
    
    private fun loadMovieCast(movieId: Int) {
        viewModelScope.launch {
            repository.getMovieCredits(movieId)
                .onSuccess { credits ->
                    _cast.value = credits.cast?.take(10)?.map {
                        Cast(it.id, it.name, it.character ?: "", it.profilePath)
                    } ?: emptyList()
                }
        }
    }
    
    private fun loadTvShowCast(tvId: Int) {
        viewModelScope.launch {
            repository.getTvShowCredits(tvId)
                .onSuccess { credits ->
                    _cast.value = credits.cast?.take(10)?.map {
                        Cast(it.id, it.name, it.character ?: "", it.profilePath)
                    } ?: emptyList()
                }
        }
    }
    
    fun loadSeasonEpisodes(tvId: Int, seasonNumber: Int) {
        viewModelScope.launch {
            repository.getSeasonDetails(tvId, seasonNumber)
                .onSuccess { seasonDetails ->
                    _selectedSeason.value = Season(
                        id = seasonDetails.id,
                        seasonNumber = seasonDetails.seasonNumber,
                        name = seasonDetails.name,
                        overview = seasonDetails.overview ?: "",
                        posterPath = seasonDetails.posterPath,
                        airDate = seasonDetails.airDate,
                        episodeCount = seasonDetails.episodes.size
                    )
                    _episodes.value = seasonDetails.episodes.map {
                        Episode(
                            id = it.id,
                            episodeNumber = it.episodeNumber,
                            seasonNumber = it.seasonNumber,
                            name = it.name,
                            overview = it.overview ?: "",
                            stillPath = it.stillPath,
                            airDate = it.airDate,
                            voteAverage = it.voteAverage ?: 0.0,
                            runtime = it.runtime
                        )
                    }
                }
        }
    }
    
    private fun checkFavoriteStatus(id: String) {
        viewModelScope.launch {
            repository.isFavorite(id).collect {
                _isFavorite.value = it
            }
        }
    }
    
    fun toggleFavorite(
        id: String,
        mediaType: String,
        tmdbId: Int,
        title: String,
        posterPath: String?,
        voteAverage: Double
    ) {
        viewModelScope.launch {
            if (_isFavorite.value) {
                repository.removeFavorite(id)
            } else {
                repository.addFavorite(
                    FavoriteEntity(
                        id = id,
                        mediaType = mediaType,
                        tmdbId = tmdbId,
                        title = title,
                        posterPath = posterPath,
                        voteAverage = voteAverage
                    )
                )
            }
        }
    }
}
