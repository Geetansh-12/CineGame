package com.example.cinegamehub.api

import androidx.contentpager.content.Query
import com.example.cinegamehub.models.SearchResult
import com.example.cinegamehub.models.TvShow
import retrofit2.Call
import retrofit2.http.GET

interface TvMazeApi {

    // This endpoint gets a list of shows
    @GET("shows")
    fun getPopularShows(): Call<List<TvShow>>
    @GET("search/shows")
    fun searchShows(@retrofit2.http.Query("q") query: String): Call<List<SearchResult>>
}