package com.moviemania.app.util

object Constants {
    // TODO: Replace with your TMDB API key
    const val TMDB_API_KEY = "444bbb1b0444cc81cce9f7c70b722309"
    const val TMDB_IMAGE_BASE_URL = "https://image.tmdb.org/t/p/"
    const val TMDB_POSTER_SIZE = "w500"
    const val TMDB_BACKDROP_SIZE = "w1280"
    const val TMDB_PROFILE_SIZE = "w185"
    
    // Baseline fallback used when remote Vidsrc config cannot be loaded.
    const val DEFAULT_VIDSRC_BASE_URL = "https://vidsrc.to"
    
    // Player URL builders
    fun getMoviePlayerUrl(
        tmdbId: String,
        subtitleLanguageCode: String = SubtitleLanguage.ENGLISH.code,
        vidsrcBaseUrl: String = DEFAULT_VIDSRC_BASE_URL
    ): String {
        val normalizedBaseUrl = normalizeVidsrcBaseUrl(vidsrcBaseUrl)
        // Format: https://vidsrc.to/embed/movie/385687?ds_lang=en&autoplay=1
        val langParam = if (subtitleLanguageCode != SubtitleLanguage.NONE.code) "ds_lang=$subtitleLanguageCode&" else ""
        return "$normalizedBaseUrl/embed/movie/$tmdbId?${langParam}autoplay=1"
    }
    
    fun getTvPlayerUrl(
        tmdbId: String,
        season: Int,
        episode: Int,
        subtitleLanguageCode: String = SubtitleLanguage.ENGLISH.code,
        vidsrcBaseUrl: String = DEFAULT_VIDSRC_BASE_URL
    ): String {
        val normalizedBaseUrl = normalizeVidsrcBaseUrl(vidsrcBaseUrl)
        // Format: https://vidsrc.to/embed/tv/1399/1-1?ds_lang=en&autoplay=1&autonext=1
        val langParam = if (subtitleLanguageCode != SubtitleLanguage.NONE.code) "ds_lang=$subtitleLanguageCode&" else ""
        return "$normalizedBaseUrl/embed/tv/$tmdbId/$season-$episode?${langParam}autoplay=1&autonext=1"
    }

    fun getVidsrcRefererUrl(vidsrcBaseUrl: String = DEFAULT_VIDSRC_BASE_URL): String {
        return "${normalizeVidsrcBaseUrl(vidsrcBaseUrl)}/"
    }
    
    // Image URL builders
    fun getPosterUrl(path: String?): String? {
        return path?.let { "$TMDB_IMAGE_BASE_URL$TMDB_POSTER_SIZE$it" }
    }
    
    fun getBackdropUrl(path: String?): String? {
        return path?.let { "$TMDB_IMAGE_BASE_URL$TMDB_BACKDROP_SIZE$it" }
    }
    
    fun getProfileUrl(path: String?): String? {
        return path?.let { "$TMDB_IMAGE_BASE_URL$TMDB_PROFILE_SIZE$it" }
    }
    
    // Subtitle languages
    enum class SubtitleLanguage(val code: String, val displayName: String) {
        NONE("none", "No Subtitles"),
        ENGLISH("en", "English"),
        SINHALA("si", "Sinhala")
    }

    private fun normalizeVidsrcBaseUrl(baseUrl: String): String {
        return baseUrl.trim().trimEnd('/')
    }
}
