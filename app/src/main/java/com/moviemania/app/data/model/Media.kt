package com.moviemania.app.data.model

data class Movie(
    val id: Int,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val voteAverage: Double,
    val releaseDate: String,
    val genreIds: List<Int> = emptyList(),
    val tmdbId: String,
    val imdbId: String? = null,
    val originalLanguage: String = "en"
)

data class TvShow(
    val id: Int,
    val name: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val voteAverage: Double,
    val firstAirDate: String,
    val genreIds: List<Int> = emptyList(),
    val tmdbId: String,
    val imdbId: String? = null,
    val numberOfSeasons: Int = 0
)

data class Season(
    val id: Int,
    val seasonNumber: Int,
    val name: String,
    val overview: String,
    val posterPath: String?,
    val airDate: String?,
    val episodeCount: Int
)

data class Episode(
    val id: Int,
    val episodeNumber: Int,
    val seasonNumber: Int,
    val name: String,
    val overview: String,
    val stillPath: String?,
    val airDate: String?,
    val voteAverage: Double,
    val runtime: Int?
)

data class Genre(
    val id: Int,
    val name: String
)

data class Cast(
    val id: Int,
    val name: String,
    val character: String,
    val profilePath: String?
)

object MediaType {
    const val MOVIE = "movie"
    const val TV = "tv"
    const val ANIME = "anime"
}
