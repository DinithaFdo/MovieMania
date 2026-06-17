package com.moviemania.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moviemania.app.data.model.Movie
import com.moviemania.app.data.model.TvShow
import com.moviemania.app.data.repository.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SearchViewModel(private val repository: MovieRepository) : ViewModel() {
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    private val _movieResults = MutableStateFlow<UiState<List<Movie>>>(UiState.Success(emptyList()))
    val movieResults: StateFlow<UiState<List<Movie>>> = _movieResults.asStateFlow()
    
    private val _tvResults = MutableStateFlow<UiState<List<TvShow>>>(UiState.Success(emptyList()))
    val tvResults: StateFlow<UiState<List<TvShow>>> = _tvResults.asStateFlow()
    
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        if (query.length >= 2) {
            searchContent(query)
        } else {
            _movieResults.value = UiState.Success(emptyList())
            _tvResults.value = UiState.Success(emptyList())
        }
    }
    
    private fun searchContent(query: String) {
        searchMovies(query)
        searchTvShows(query)
    }
    
    private fun searchMovies(query: String) {
        viewModelScope.launch {
            _movieResults.value = UiState.Loading
            repository.searchMovies(query)
                .onSuccess { _movieResults.value = UiState.Success(it) }
                .onFailure { _movieResults.value = UiState.Error(it.message ?: "Unknown error") }
        }
    }
    
    private fun searchTvShows(query: String) {
        viewModelScope.launch {
            _tvResults.value = UiState.Loading
            repository.searchTvShows(query)
                .onSuccess { _tvResults.value = UiState.Success(it) }
                .onFailure { _tvResults.value = UiState.Error(it.message ?: "Unknown error") }
        }
    }
    
    fun saveSearchQuery(query: String) {
        if (query.isNotBlank()) {
            viewModelScope.launch {
                repository.addSearchQuery(query)
            }
        }
    }
}
