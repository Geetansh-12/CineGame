package com.example.cinegamehub.api

import com.example.cinegamehub.models.SearchResult
import com.example.cinegamehub.models.TvShow
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query // <-- This is the correct Retrofit import!

interface TvMazeApi {

    // This endpoint gets a list of shows
    @GET("shows")
    fun getPopularShows(): Call<List<TvShow>>

    @GET("search/shows")
    fun searchShows(@Query("q") query: String): Call<List<SearchResult>> // Cleaned this up!

    // Using page 1 (or any other number) to get a fresh batch of shows for the "Trending" tab
    @GET("shows")
    fun getTrendingShows(
        @Query("page") page: Int = 1 // TVMaze uses pagination (0 is the first page, 1 is the next, etc.)
    ): Call<List<TvShow>>
}