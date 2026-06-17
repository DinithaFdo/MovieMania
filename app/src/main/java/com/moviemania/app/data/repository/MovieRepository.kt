package com.moviemania.app.data.repository

import com.moviemania.app.data.local.ContinueWatchingDao
import com.moviemania.app.data.local.ContinueWatchingEntity
import com.moviemania.app.data.local.FavoriteDao
import com.moviemania.app.data.local.FavoriteEntity
import com.moviemania.app.data.local.SearchHistoryDao
import com.moviemania.app.data.local.SearchHistoryEntity
import com.moviemania.app.data.model.*
import com.moviemania.app.data.model.tmdb.*
import com.moviemania.app.data.remote.TmdbApiService
import com.moviemania.app.util.Constants
import kotlinx.coroutines.flow.Flow

class MovieRepository(
    private val tmdbApi: TmdbApiService,
    private val favoriteDao: FavoriteDao,
    private val continueWatchingDao: ContinueWatchingDao,
    private val searchHistoryDao: SearchHistoryDao
) {
    
    // Movies
    suspend fun getPopularMovies(page: Int = 1): Result<List<Movie>> = runCatching {
        val response = tmdbApi.getPopularMovies(Constants.TMDB_API_KEY, page)
        response.results.map { it.toMovie() }
    }
    
    suspend fun getTrendingMovies(page: Int = 1): Result<List<Movie>> = runCatching {
        val response = tmdbApi.getTrendingMovies(Constants.TMDB_API_KEY, page)
        response.results.map { it.toMovie() }
    }
    
    suspend fun getTopRatedMovies(page: Int = 1): Result<List<Movie>> = runCatching {
        val response = tmdbApi.getTopRatedMovies(Constants.TMDB_API_KEY, page)
        response.results.map { it.toMovie() }
    }
    
    suspend fun getMovieDetails(movieId: Int): Result<TmdbMovieDetails> = runCatching {
        tmdbApi.getMovieDetails(movieId, Constants.TMDB_API_KEY)
    }
    
    suspend fun getMovieCredits(movieId: Int): Result<TmdbCredits> = runCatching {
        tmdbApi.getMovieCredits(movieId, Constants.TMDB_API_KEY)
    }
    
    suspend fun discoverMovies(genres: String? = null, page: Int = 1): Result<List<Movie>> = runCatching {
        val response = tmdbApi.discoverMovies(Constants.TMDB_API_KEY, page, genres)
        response.results.map { it.toMovie() }
    }
    
    // TV Shows
    suspend fun getPopularTvShows(page: Int = 1): Result<List<TvShow>> = runCatching {
        val response = tmdbApi.getPopularTvShows(Constants.TMDB_API_KEY, page)
        response.results.map { it.toTvShow() }
    }
    
    suspend fun getTrendingTvShows(page: Int = 1): Result<List<TvShow>> = runCatching {
        val response = tmdbApi.getTrendingTvShows(Constants.TMDB_API_KEY, page)
        response.results.map { it.toTvShow() }
    }
    
    suspend fun getTopRatedTvShows(page: Int = 1): Result<List<TvShow>> = runCatching {
        val response = tmdbApi.getTopRatedTvShows(Constants.TMDB_API_KEY, page)
        response.results.map { it.toTvShow() }
    }
    
    suspend fun getTvShowDetails(tvId: Int): Result<TmdbTvDetails> = runCatching {
        tmdbApi.getTvShowDetails(tvId, Constants.TMDB_API_KEY)
    }
    
    suspend fun getTvShowCredits(tvId: Int): Result<TmdbCredits> = runCatching {
        tmdbApi.getTvShowCredits(tvId, Constants.TMDB_API_KEY)
    }
    
    suspend fun getSeasonDetails(tvId: Int, seasonNumber: Int): Result<TmdbSeasonDetails> = runCatching {
        tmdbApi.getSeasonDetails(tvId, seasonNumber, Constants.TMDB_API_KEY)
    }
    
    suspend fun discoverTvShows(genres: String? = null, page: Int = 1): Result<List<TvShow>> = runCatching {
        val response = tmdbApi.discoverTvShows(Constants.TMDB_API_KEY, page, genres)
        response.results.map { it.toTvShow() }
    }
    
    // Anime
    suspend fun getAnime(page: Int = 1): Result<List<TvShow>> = runCatching {
        val response = tmdbApi.getAnime(Constants.TMDB_API_KEY, page)
        response.results.map { it.toTvShow() }
    }
    
    // Search
    suspend fun searchMovies(query: String, page: Int = 1): Result<List<Movie>> = runCatching {
        val response = tmdbApi.searchMovies(Constants.TMDB_API_KEY, query, page)
        response.results.map { it.toMovie() }
    }
    
    suspend fun searchTvShows(query: String, page: Int = 1): Result<List<TvShow>> = runCatching {
        val response = tmdbApi.searchTvShows(Constants.TMDB_API_KEY, query, page)
        response.results.map { it.toTvShow() }
    }
    
    // Genres
    suspend fun getMovieGenres(): Result<List<Genre>> = runCatching {
        tmdbApi.getMovieGenres(Constants.TMDB_API_KEY).genres.map {
            Genre(it.id, it.name)
        }
    }
    
    suspend fun getTvGenres(): Result<List<Genre>> = runCatching {
        tmdbApi.getTvGenres(Constants.TMDB_API_KEY).genres.map {
            Genre(it.id, it.name)
        }
    }
    
    // Favorites
    fun getAllFavorites(): Flow<List<FavoriteEntity>> = favoriteDao.getAllFavorites()
    
    fun isFavorite(id: String): Flow<Boolean> = favoriteDao.isFavorite(id)
    
    suspend fun addFavorite(favorite: FavoriteEntity) = favoriteDao.insertFavorite(favorite)
    
    suspend fun removeFavorite(id: String) = favoriteDao.deleteFavoriteById(id)
    
    // Continue Watching
    fun getAllContinueWatching(): Flow<List<ContinueWatchingEntity>> =
        continueWatchingDao.getAllContinueWatching()
    
    suspend fun addContinueWatching(item: ContinueWatchingEntity) =
        continueWatchingDao.insertContinueWatching(item)
    
    suspend fun removeContinueWatching(id: String) =
        continueWatchingDao.deleteContinueWatchingById(id)
    
    // Search History
    fun getRecentSearches(): Flow<List<SearchHistoryEntity>> =
        searchHistoryDao.getRecentSearches()
    
    suspend fun addSearchQuery(query: String) {
        searchHistoryDao.insertSearch(SearchHistoryEntity(query = query))
    }
    
    suspend fun clearSearchHistory() = searchHistoryDao.clearAll()
}

// Extension functions for mapping
private fun TmdbMovie.toMovie() = Movie(
    id = id,
    title = title,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    voteAverage = voteAverage,
    releaseDate = releaseDate ?: "",
    genreIds = genreIds ?: emptyList(),
    tmdbId = id.toString(),
    originalLanguage = originalLanguage ?: "en"
)

private fun TmdbTv.toTvShow() = TvShow(
    id = id,
    name = name,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    voteAverage = voteAverage,
    firstAirDate = firstAirDate ?: "",
    genreIds = genreIds ?: emptyList(),
    tmdbId = id.toString()
)
