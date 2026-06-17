package com.moviemania.app.data.model.vidsrc

import com.google.gson.annotations.SerializedName

data class VidsrcListResponse(
    val data: List<VidsrcContent>
)

data class VidsrcContent(
    val imdb: String?,
    val tmdb: String,
    val title: String
)

data class VidsrcSubtitle(
    val label: String,
    val file: String,
    val kind: String = "captions"
)
