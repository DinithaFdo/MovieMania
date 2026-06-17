package com.moviemania.app.data.remote

import com.moviemania.app.data.model.vidsrc.VidsrcListResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface VidsrcApiService {
    
    @GET("api/list/movie")
    suspend fun getMovieList(
        @Query("page") page: Int = 1
    ): VidsrcListResponse
    
    @GET("api/list/tv")
    suspend fun getTvShowList(
        @Query("page") page: Int = 1
    ): VidsrcListResponse
}
